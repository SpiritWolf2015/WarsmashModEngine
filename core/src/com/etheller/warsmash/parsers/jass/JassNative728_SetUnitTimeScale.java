package com.etheller.warsmash.parsers.jass;

import java.util.List;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.visitor.ObjectJassValueVisitor;
import com.etheller.interpreter.ast.value.visitor.RealJassValueVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

public class JassNative728_SetUnitTimeScale implements JassFunction {
	private final War3MapViewer war3MapViewer;

	public JassNative728_SetUnitTimeScale(final War3MapViewer war3MapViewer) {
		this.war3MapViewer = war3MapViewer;
	}

	@Override
	public JassValue call(final List<JassValue> arguments, final GlobalScope globalScope,
			final TriggerExecutionScope triggerScope) {

						final CUnit whichUnit = arguments.get(0).visit(ObjectJassValueVisitor.getInstance());
						final float timeScale = arguments.get(1).visit(RealJassValueVisitor.getInstance()).floatValue();
						final RenderUnit renderPeer = war3MapViewer.getRenderPeer(whichUnit);
						if (renderPeer == null) { return null; }
						renderPeer.instance.setAnimationSpeed(timeScale);
						return null;

	}
}
