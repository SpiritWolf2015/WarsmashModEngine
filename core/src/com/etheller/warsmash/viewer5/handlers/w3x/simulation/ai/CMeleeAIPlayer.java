package com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai;

import java.util.Random;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRace;

/** 职责：组合档位、端口与决策分层的 AI 玩家控制器，不抽取播种随机流。 */
public final class CMeleeAIPlayer {

	private final int playerIndex;
	private final CMeleeAIDifficultyProfile profile;
	private final CMeleeAIRacePort port;
	private final CMeleeAIDecision decision;
	private int decisions;

	public CMeleeAIPlayer(final int playerIndex, final AIDifficulty difficulty) {
		this.playerIndex = playerIndex;
		this.profile = new CMeleeAIDifficultyProfile(difficulty);
		this.port = CMeleeAIRacePort.forRace(new CRace(1));
		this.decision = new CMeleeAIDecision(this.profile);
		this.decisions = 0;
	}

	public boolean onTick(final int gameTurnTick, final Random seededRandom) {
		final boolean run = this.decision.shouldRunBuildPass(gameTurnTick)
				|| this.decision.shouldRunArmyPass(gameTurnTick)
				|| this.decision.shouldRunCastPass(gameTurnTick);
		if (run) {
			this.decisions++;
		}
		return run;
	}

	public int getPlayerIndex() {
		return this.playerIndex;
	}

	public CMeleeAIDifficultyProfile getProfile() {
		return this.profile;
	}

	public CMeleeAIRacePort getPort() {
		return this.port;
	}

	public CMeleeAIDecision getDecision() {
		return this.decision;
	}

	public int getDecisions() {
		return this.decisions;
	}
}
