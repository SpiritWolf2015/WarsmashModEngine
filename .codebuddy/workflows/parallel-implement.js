export const meta = {
  name: 'parallel-implement',
  description: '按不相交文件所有权 manifest 分组并行实施一个 openspec change，合并后的全量门禁与构建交 leader 单点执行',
  whenToUse: '实施 openspec change 且能写出交集为空的「agent → 文件集合」manifest 时。仅用户显式要求多 agent 编排时调用。args 传 JSON manifest 数组或 change 名加 leader 预备的 manifest。',
  phases: [
    { title: 'Implement', detail: '按所有权分组并行实施' },
    { title: 'Verify', detail: '合并后交 leader 单点验证' },
  ],
}

// shared 行：任何并行阶段都不得触碰，只能由 leader 在串行阶段单点修改。
const SHARED = [
  'CODEBUDDY.md',
  'build.gradle',
  'settings.gradle',
  '.github/workflows/ci.yml',
  'tools/check_all.py',
]

const COLLAB = `【协作边界 · 铁律】
1. 文件所有权：你只被分配了一组文件。只碰这组文件，越界文件一律不动。
   需要改别人的文件 -> 停下来报告，写进 out_of_scope_findings，不要自己动手。
2. 接口契约：契约已锁在 design.md，双方都不得擅自改动；发现契约需要改 -> 停下来报告。
3. 不要 git add / commit / push（提交由 leader 单点执行）；远端同步仅程序员手动、例外无。
4. 不要跑全量 python tools/check_all.py 与 ./gradlew build（并发会撞 gradle daemon 与 ~/.gradle，全量由 leader 单点执行）。
   只跑分配给你的定向验证；无 sourceSets.test 时退化为单门禁脚本或编译检查，不自报「已测」。
5. 所有 subagent 继承 permissions.deny 与 PreToolUse hook；core.autocrlf=true 下禁批量 sed -i。
6. 报告时说清：改了哪些文件、实现了什么、定向验证结果、哪些该做但因越界没做。`

const REPORT_TEMPLATE = `{
  "group": "组名",
  "files_changed": ["相对路径"],
  "implemented": "实现了什么",
  "targeted_checks": ["跑过的定向验证命令"],
  "out_of_scope_findings": ["越界发现（只报告不动手）"]
}`

const NO_TOOL_NOTE = `【输出方式 · 必读】
本环境没有 StructuredOutput 工具，不要调用它，也不要去找它。
把结果作为最终回复文本直接输出，只能是一个 JSON（可放在 json 代码块里，块外不写其它文字）。
字段名必须严格照抄模板，不得改名、不得增删字段。`

function parseJSON(text, wantKey) {
  if (!text) return null
  const s = String(text).trim()
  const cands = []
  try { cands.push(JSON.parse(s)) } catch (e) {}
  const blocks = s.match(/```(?:json)?[\s\S]*?```/g)
  if (blocks) {
    for (const blk of blocks) {
      const inner = blk.replace(/^```(?:json)?/, '').replace(/```$/, '').trim()
      try { cands.push(JSON.parse(inner)) } catch (e) {}
    }
  }
  for (let a = 0; a < s.length; a++) {
    if (s[a] !== '{') continue
    for (let b = s.length - 1; b > a + 1; b--) {
      if (s[b] !== '}') continue
      try { cands.push(JSON.parse(s.slice(a, b + 1))) } catch (e) {}
    }
  }
  const objs = cands.filter(o => o && typeof o === 'object')
  if (!objs.length) return null
  if (wantKey) {
    const hit = objs.find(o => o[wantKey] !== undefined)
    if (hit) return hit
  }
  return objs.sort((x, y) => Object.keys(y).length - Object.keys(x).length)[0]
}

// 返回 {conflicts, sharedHits}；conflicts 非空即中止并行，交由 leader 合并成一组或改串行。
function inspectManifest(groups) {
  const owner = new Map()
  const conflicts = []
  const sharedHits = []
  for (const g of groups) {
    for (const f of (g.files || [])) {
      if (owner.has(f)) {
        conflicts.push({ file: f, groups: [owner.get(f), g.group] })
      } else {
        owner.set(f, g.group)
      }
      if (SHARED.indexOf(f) >= 0) sharedHits.push({ file: f, group: g.group })
    }
  }
  return { conflicts: conflicts, sharedHits: sharedHits }
}

const raw = typeof args === 'string' ? args : String(args ?? '')
let groups = []
if (raw.trim().startsWith('[')) {
  try {
    groups = JSON.parse(raw.trim())
  } catch (e) {
    log('manifest 不是合法 JSON，实施中止')
    return { error: 'bad-manifest', raw: raw.slice(0, 800) }
  }
} else {
  log('args 不是 JSON manifest：请由 leader 先写出交集为空的 manifest 再启动本工作流')
  return { error: 'missing-manifest', change: raw.trim(),
    hint: 'pass a JSON array of {group, files, task, agentType}' }
}

if (!Array.isArray(groups) || groups.length === 0) {
  log('manifest 为空，实施中止')
  return { error: 'empty-manifest' }
}

const inspection = inspectManifest(groups)
if (inspection.conflicts.length > 0) {
  log('manifest 存在交集：' + inspection.conflicts.map(c => c.file + '(' + c.groups.join('/') + ')').join(' , '))
  log('按并行判据必须合并成一组或改串行，实施中止')
  return { error: 'overlapping-manifest', conflicts: inspection.conflicts,
    decision: 'merge the groups or serialize the work' }
}
if (inspection.sharedHits.length > 0) {
  log('manifest 含 shared 文件：' + inspection.sharedHits.map(c => c.file).join(' , '))
  return { error: 'shared-file-in-parallel', sharedHits: inspection.sharedHits,
    decision: 'leader handles these files in a serial phase' }
}
log('manifest 交集为空 | 分组：' + groups.map(g => g.group).join(' , '))

phase('Implement')
const implResults = await parallel(
  groups.map(g => () => {
    const prompt =
      COLLAB + '\n\n' + NO_TOOL_NOTE + '\n\n' +
      '【你的任务：实施 openspec change 的 ' + g.group + ' 组】\n\n' +
      '先读 design.md 的接口契约与 tasks.md 里属于本组的任务。\n' +
      '你被分配的文件（只碰这些）：\n' + (g.files || []).map(f => '  - ' + f).join('\n') + '\n\n' +
      '你要做的：\n' + (g.task || '按 tasks.md 实施本组任务') + '\n\n' +
      '输出 JSON（字段名一字不改）：\n' + REPORT_TEMPLATE
    return agent(prompt, { label: 'impl:' + g.group, phase: 'Implement', agentType: g.agentType })
      .then(r => ({ group: g.group, report: parseJSON(r, 'group') }))
  })
)

const done = implResults.filter(Boolean)
const dropped = groups.filter((g, i) => !implResults[i]).map(g => g.group)
if (dropped.length > 0) {
  log('未完成分组：' + dropped.join(' / ') + ' —— 后续验证结果不可信')
}
const unparseable = done.filter(d => !d.report).map(d => d.group)
if (unparseable.length > 0) {
  log('以下分组报告无法解析，视为未覆盖：' + unparseable.join(' / '))
}

phase('Verify')
// leader 单点：本工作流只登记待执行动作，不并发跑全量门禁或构建。
const leaderActions = [
  'git diff --stat 抽查实际改动，回退任何越界写入',
  'python tools/check_all.py',
  './gradlew build',
  'openspec archive（delta spec 同步 + mv 必须串行）',
  'git add / commit 并报告本地 hash 与「未推送」',
]
log('合并后验证交 leader 单点执行：' + leaderActions.join(' ; '))

return {
  manifest_groups: groups.map(g => g.group),
  implemented: done.map(d => ({ group: d.group, report: String((d.report && d.report.group) || d.report || '').slice(0, 1200) })),
  dropped_groups: dropped,
  unparseable_groups: unparseable,
  leader_actions: leaderActions,
  remote_sync: 'human-only, no exception',
}
