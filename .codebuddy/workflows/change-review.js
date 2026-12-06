export const meta = {
  name: 'change-review',
  description: '对一个 openspec change（或工作区改动）做八维度并行只读评审，每条 finding 过对抗验证后汇总',
  whenToUse: '提交前或移植收尾的质量门禁。args 传 change 目录名；留空则评审工作区未提交改动。仅用户显式要求多 agent 编排时调用。',
  phases: [
    { title: 'Scout', detail: '锁定评审范围' },
    { title: 'Review', detail: '八维度并行评审' },
    { title: 'Verify', detail: '对抗验证每条 finding' },
  ],
}

// 本会话的 workflow 运行时不提供 StructuredOutput 工具，agent() 的 schema 选项不可用。
// 一律「prompt 钉死 JSON 字段名 + 文本解析」；扫描所有候选 JSON 对象并按 wantKey 精准挑选。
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

const NO_TOOL_NOTE = `【输出方式 · 必读】
本环境没有 StructuredOutput 工具，不要调用它，也不要去找它。
把结果作为最终回复文本直接输出，只能是一个 JSON（可放在 json 代码块里，块外不写其它文字）。
字段名必须严格照抄模板，不得改名、不得增删字段。`

const COLLAB = `【协作边界 · 铁律】
1. 只读评审：不改任何代码文件，不跑全量 check_all.py / gradlew build，不 git add / commit / push。
2. 只评你那个维度的事；越界问题写进 out_of_scope_findings 并标明类别，不要越界深挖或动手。
3. findings 里每条都必须带真实 文件:行号 证据；没证据的「疑似问题」不要写进去。
4. 所有 subagent 继承 permissions.deny 与 PreToolUse hook；远端同步仅程序员手动、例外无。`

const SCOPE_TEMPLATE = `{
  "change": "change 名或 workspace",
  "theme": "本次改动的一句话主题",
  "files": ["相对路径"],
  "summary": "改动内容摘要，供后续八个维度评审参考"
}`

const FINDINGS_TEMPLATE = `{
  "findings": [
    {
      "file": "相对路径",
      "line": "行号或范围",
      "evidence": "真实代码片段或事实，必须是你读到的",
      "why": "为什么算问题",
      "fix_hint": "怎么改",
      "severity": "high 或 medium 或 low"
    }
  ],
  "checked_and_clean": ["本维度已核对且无问题的方面"],
  "uncertain": ["需要人工判断的点"],
  "out_of_scope_findings": ["越界发现（只报告不动手）"]
}`

const VERDICT_TEMPLATE = `{
  "refuted": true,
  "reason": "推翻或支持的依据",
  "corrections": "若认定不成立，指出错在哪"
}`

// 评审维度表；与 .codebuddy/agents/critic.md 的审查清单、门禁的 DIMENSION_KEYS 同步
const DIMENSIONS = [
  {
    key: 'rule-compliance',
    title: '规则合规与已知陷阱',
    task: '逐条核对 CODEBUDDY.md 的长期规则与已知陷阱、Git 操作边界（例外无、禁止间接形式）、ini 路径正斜杠、资产版本 1.22-1.32.10。',
  },
  {
    key: 'lockstep-thread',
    title: '锁步确定性与线程归属',
    task: '核对 20 Hz 固定步长、simulation.getSeededRandom()、无未播种 RNG / 墙钟 / 线程调度；游戏状态只在渲染线程访问，网络线程经 Gdx.app.postRunnable() 回交。',
  },
  {
    key: 'hotswap-size',
    title: 'Java 热更形态与规模',
    task: '核对 H1 一文件一主体、H2 无 lambda / 方法引用、H3 无任何 switch 语法；类 <=2000 与方法 <=200 有效行；生成源码排除。',
  },
  {
    key: 'format-encoding-language',
    title: '格式、编码与注释语言',
    task: '核对 java-code-format.md 排版、UTF-8 无 BOM / LF / 末尾换行 / 无行尾空格；手写源码注释中文、运行时诊断英文。',
  },
  {
    key: 'architecture-principles',
    title: '架构原则检查表',
    task: '先全文读 docs/development/architecture-principles.md，再按检查项 1-10 逐条核对；每条 finding 的 why 写明违反的条目号；原则不得放宽硬红线。',
  },
  {
    key: 'spec-task-consistency',
    title: '规格与任务一致性',
    task: '核对 proposal / specs / design / tasks 四件套是否互相打架、每条 #### Scenario: 有无可执行验证、design.md 是否含「架构原则合规」表、任务是否如实勾选。',
  },
  {
    key: 'copyright-license',
    title: '版权头与许可',
    task: '核对转写文件前 30 行版权声明、AGPL-3.0 边界、新增依赖许可证、是否复制只读参考项目代码。',
  },
  {
    key: 'gate-ci-impact',
    title: '门禁与 CI 影响',
    task: '核对 tools/checks/check_*.py 与 check_all.py 统一入口是否受影响、CI 三个 job 是否同口径、run 是否单行且无远端同步命令、fetch-depth: 0 与增量基线是否仍成立；另审全部 diff 的跨模块调用链集成一致性。',
  },
]

const raw = typeof args === 'string' ? args : String(args ?? '')
const change = raw.trim()

phase('Scout')
const scope = await agent(
  COLLAB + '\n\n' + NO_TOOL_NOTE + '\n\n' +
  '【你的任务：锁定评审范围】\n' +
  (change
    ? '目标 openspec change：' + change + '（目录 openspec/changes/' + change + '/ 或 openspec/changes/archive/ 下带日期的同名目录）\n'
    : '未指定 change，请评审工作区未提交的改动。\n') +
  '只执行只读命令：\n' +
  '- 若指定了 change：读它的 proposal.md / design.md / tasks.md；用 git log --oneline -20 找出对应提交，再用 git show --stat <该提交> 列出改动文件\n' +
  '- 若未指定：用 git status --porcelain 与 git diff --stat 看工作区改动\n\n' +
  '输出 JSON（字段名一字不改）：\n' + SCOPE_TEMPLATE,
  { label: 'scout', phase: 'Scout', agentType: 'critic' }
)

const scopeObj = parseJSON(scope, 'files')
if (!scopeObj || !Array.isArray(scopeObj.files) || scopeObj.files.length === 0) {
  log('Scout 未锁定到任何文件，评审中止（不要基于空范围假装评审过）')
  return { error: 'empty-scope', change: change, scout_raw: String(scope || '').slice(0, 800) }
}
log('评审范围：' + scopeObj.files.length + ' 个文件 | 主题：' + scopeObj.theme)

const SCOPE_TEXT =
  '本次评审范围（只对这批文件下结论，不要扩大）：\n' +
  '主题：' + scopeObj.theme + '\n' +
  '改动摘要：' + scopeObj.summary + '\n' +
  '文件清单：\n' + (scopeObj.files || []).map(f => '  - ' + f).join('\n')

phase('Review')
const results = await pipeline(
  DIMENSIONS,
  (d) => {
    const prompt =
      COLLAB + '\n\n' + NO_TOOL_NOTE + '\n\n' +
      '【评审维度：' + d.title + '】\n\n' + SCOPE_TEXT + '\n\n' +
      '你要做的：\n' + d.task + '\n\n' +
      '输出 JSON（字段名一字不改）：\n' + FINDINGS_TEMPLATE
    return agent(prompt, { label: 'review:' + d.key, phase: 'Review', agentType: 'critic' })
      .then(t => parseJSON(t, 'findings'))
  },
  (parsed, d) => {
    if (!parsed) {
      log('维度 ' + d.key + ' 输出无法解析，视为该维度未覆盖')
      return { dimension: d.key, parseFailed: true, items: [] }
    }
    const fs = Array.isArray(parsed.findings) ? parsed.findings : []
    if (!fs.length) {
      return { dimension: d.key, items: [], clean: parsed.checked_and_clean || [],
        uncertain: parsed.uncertain || [], outOfScope: parsed.out_of_scope_findings || [] }
    }
    return parallel(fs.map(f => () =>
      agent(
        COLLAB + '\n\n' + NO_TOOL_NOTE + '\n\n' +
        '【对抗验证：尝试推翻下面这个 finding】\n' +
        '维度：' + d.title + '\n' +
        'finding：' + JSON.stringify(f, null, 2) + '\n\n' +
        '默认立场是 refuted=true（不成立），除非你打开文件亲自确认后能找到确凿证据支持它。\n' +
        '重点核查：文件与行号是否真实存在、证据是否真的支撑结论、是否把风格偏好当成缺陷、是否越界。\n\n' +
        '只输出下面的 VERDICT JSON：\n' + VERDICT_TEMPLATE,
        { label: 'verify:' + d.key, phase: 'Verify' }
      ).then(v => ({ ...f, dimension: d.key, verdict: parseJSON(v, 'refuted') }))
    )).then(items => ({ dimension: d.key, items: items.filter(Boolean),
      clean: parsed.checked_and_clean || [], uncertain: parsed.uncertain || [],
      outOfScope: parsed.out_of_scope_findings || [] }))
  }
)

const flats = results.filter(Boolean)
const parseFailed = flats.filter(r => r.parseFailed).map(r => r.dimension)
const allItems = flats.flatMap(r => (r.items || []).map(i => ({ ...i, dimension: i.dimension || r.dimension })))
// 验证阶段故意不指定 agentType：评审角色的系统提示写死了自己的输出格式，会覆盖 VERDICT 字段。
const confirmed = allItems.filter(i => i.verdict && i.verdict.refuted === false)
const rejected = allItems.filter(i => !i.verdict || i.verdict.refuted !== false)
const cleanNotes = flats.flatMap(r => (r.clean || []).map(c => r.dimension + ': ' + c))
const uncertain = flats.flatMap(r => (r.uncertain || []).map(c => r.dimension + ': ' + c))
const outOfScope = flats.flatMap(r => (r.outOfScope || []).map(c => r.dimension + ': ' + c))

const rank = { high: 0, medium: 1, low: 2 }
confirmed.sort((a, b) => (rank[a.severity] ?? 3) - (rank[b.severity] ?? 3))

if (parseFailed.length > 0) {
  log('以下维度未被覆盖：' + parseFailed.join(' / '))
}
log('确认问题 ' + confirmed.length + ' 条（已过对抗验证），推翻 ' + rejected.length + ' 条')

return {
  change: change || 'workspace',
  theme: scopeObj.theme,
  files_reviewed: scopeObj.files,
  confirmed_findings: confirmed.map(c => ({ dimension: c.dimension, severity: c.severity,
    file: c.file, line: c.line, why: c.why, fix_hint: c.fix_hint })),
  rejected_findings: rejected.map(c => ({ dimension: c.dimension, file: c.file,
    why: (c.verdict && c.verdict.reason) || '验证输出无法解析' })),
  dimensions_not_covered: parseFailed,
  checked_and_clean: cleanNotes,
  uncertain: uncertain,
  out_of_scope_findings: outOfScope,
}
