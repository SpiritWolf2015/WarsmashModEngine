package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.HandleJassValue;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai.AIDifficulty;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerJass;

/** 职责：把 GetAIDifficulty 委托到 melee AI 环境的槽位难度映射。 */
public class JassAIGetAIDifficulty implements JassFunction {
	private final CommonEnvironment commonEnvironment;
	private final HandleJassType aidifficultyType;

	public JassAIGetAIDifficulty(final CommonEnvironment commonEnvironment,
			final HandleJassType aidifficultyType) {
		this.commonEnvironment = commonEnvironment;
		this.aidifficultyType = aidifficultyType;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {
		final CPlayerJass whichPlayer = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
		final JassAIEnvironment aiEnvironment = this.commonEnvironment.getAIEnvironment();
		final AIDifficulty difficulty = (aiEnvironment == null) ? AIDifficulty.NORMAL
				: aiEnvironment.getAIDifficulty(whichPlayer.getId());
		return new HandleJassValue(this.aidifficultyType, difficulty);
	}
}
