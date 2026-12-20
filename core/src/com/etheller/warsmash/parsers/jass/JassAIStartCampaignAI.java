package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.StringJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerJass;

/** 职责：把 StartCampaignAI 的启动请求委托到 melee AI 环境。 */
public class JassAIStartCampaignAI implements JassFunction {
	private final CommonEnvironment commonEnvironment;

	public JassAIStartCampaignAI(final CommonEnvironment commonEnvironment) {
		this.commonEnvironment = commonEnvironment;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {
		final JassAIEnvironment aiEnvironment = this.commonEnvironment.getAIEnvironment();
		if (aiEnvironment != null) {
			final CPlayerJass whichPlayer = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
			final String script = arguments.get(1).visit(StringJassValueVisitor.getInstance());
			aiEnvironment.startAI(whichPlayer.getId(), script);
		}
		return null;
	}
}
