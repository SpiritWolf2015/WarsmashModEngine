package com.etheller.warsmash.parsers.jass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.etheller.interpreter.ast.debug.JassException;
import com.etheller.interpreter.ast.execution.JassThread;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.util.InitializationDiagnostics;
import com.etheller.interpreter.ast.util.JassProgram;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai.AIDifficulty;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai.CMeleeAIPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.CBasePlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CPlayerSlotState;

/** melee AI 脚本环境：复用既有 JASS 程序与 20 Hz 线程队列，装配 AI 专用 native 并启动电脑槽位线程。 */
public class JassAIEnvironment {
	private static final String AI_ENTRY_FUNCTION = "InitAI";

	private final JassProgram jassProgramVisitor;
	private final War3MapConfig mapConfig;
	private final Set<Integer> startedPlayers = new HashSet<>();
	private final Map<Integer, CMeleeAIPlayer> meleeAIPlayers = new HashMap<>();
	private boolean aiMainThreadDeclared;

	JassAIEnvironment(final JassProgram jassProgramVisitor, final War3MapConfig mapConfig) {
		this.jassProgramVisitor = jassProgramVisitor;
		this.mapConfig = mapConfig;
		jassProgramVisitor.getJassNativeManager().createNative("StartThread", new JassAI_StartThread());
		jassProgramVisitor.getJassNativeManager().createNative("Sleep", new JassAI_Sleep());
	}

	/** 标记 AI 脚本自身是否声明了 main 函数，避免把地图脚本的 main 当成 AI 入口重复排队。 */
	public void setAIMainThreadDeclared(final boolean aiMainThreadDeclared) {
		this.aiMainThreadDeclared = aiMainThreadDeclared;
	}

	/** 排队 AI 脚本自身声明的 main 线程；脚本无该入口时给英文诊断且不阻断。 */
	public void main() {
		final GlobalScope globals = this.jassProgramVisitor.getGlobals();
		if (!this.aiMainThreadDeclared || (globals.getFunctionDefinitionByName("main") == null)) {
			InitializationDiagnostics.reportMissingThread("ai_main");
			return;
		}
		try {
			final JassThread mainThread = globals.createThread("main", Collections.emptyList(),
					TriggerExecutionScope.EMPTY);
			globals.queueThread(mainThread);
		}
		catch (final Exception exc) {
			throw new JassException(globals, "Exception on Line " + globals.getLineNumber(), exc);
		}
	}

	/** 为所有电脑槽位按 AIDifficulty 排队 AI 线程，USER 槽位不排队。 */
	public void startComputerPlayers() {
		for (int i = 0; i < this.mapConfig.getPlayerCount(); i++) {
			final CBasePlayer player = this.mapConfig.getPlayer(i);
			if ((player.getController() == CMapControl.COMPUTER)
					&& (player.getSlotState() == CPlayerSlotState.PLAYING)) {
				startAI(i, "");
			}
		}
	}

	/** 由 StartMeleeAI 一类启动 native 委托，按槽位去重排队 AI 脚本线程。 */
	public void startAI(final int playerIndex, final String script) {
		final GlobalScope globals = this.jassProgramVisitor.getGlobals();
		if (globals.getFunctionDefinitionByName(AI_ENTRY_FUNCTION) == null) {
			InitializationDiagnostics.reportMissingThread(AI_ENTRY_FUNCTION);
			return;
		}
		if (!this.startedPlayers.add(playerIndex)) {
			return;
		}
		final AIDifficulty difficulty = getAIDifficulty(playerIndex);
		this.meleeAIPlayers.put(playerIndex, new CMeleeAIPlayer(playerIndex, difficulty));
		globals.queueThread(globals.createThread(AI_ENTRY_FUNCTION, Collections.emptyList(),
				TriggerExecutionScope.EMPTY));
		Jass2.LOGGER.info("Melee AI thread queued: player=" + playerIndex + " difficulty=" + difficulty
				+ " script=" + script);
	}

	/** 取槽位难度；未配置时按 NORMAL 兜底，不改动槽位状态。 */
	public AIDifficulty getAIDifficulty(final int playerIndex) {
		final AIDifficulty difficulty = this.mapConfig.getPlayer(playerIndex).getAIDifficulty();
		return (difficulty == null) ? AIDifficulty.NORMAL : difficulty;
	}

	/** 返回按槽位登记的 Java AI 控制器，供诊断与确定性断言使用。 */
	public Map<Integer, CMeleeAIPlayer> getMeleeAIPlayers() {
		return Collections.unmodifiableMap(this.meleeAIPlayers);
	}

	/** 返回已排队 AI 线程的槽位索引，按升序，供诊断与确定性断言使用。 */
	public List<Integer> getStartedPlayerIndices() {
		final List<Integer> indices = new ArrayList<>(this.startedPlayers);
		Collections.sort(indices);
		return indices;
	}
}
