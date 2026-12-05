package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.structural;
import com.etheller.warsmash.parsers.jass.JassTextGeneratorUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.parsers.jass.JassTextGenerator;
import com.etheller.warsmash.parsers.jass.JassTextGeneratorCallStmt;
import com.etheller.warsmash.parsers.jass.JassTextGeneratorStmt;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.floatcallbacks.ABFloatCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.locationcallbacks.ABLocationCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABCondition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;

public class ABActionIterateUnitsInRangeOfLocationMatchingConditionAnon202 implements JassTextGeneratorStmt {
	private final ABActionIterateUnitsInRangeOfLocationMatchingCondition outer;

	public ABActionIterateUnitsInRangeOfLocationMatchingConditionAnon202(final ABActionIterateUnitsInRangeOfLocationMatchingCondition outer) {
		this.outer = outer;
	}

	@Override
	public void generateJassEquivalent(int indent, final JassTextGenerator jassTextGenerator) {
					final StringBuilder sb = new StringBuilder();
					JassTextGeneratorUtil.indent(indent, sb);
					sb.append("SetLocalStoreUnitHandle(" + jassTextGenerator.getTriggerLocalStore()
							+ ", AB_LOCAL_STORE_KEY_MATCHINGUNIT + I2S(" + jassTextGenerator.getCastId() + "), "
							+ "GetFilterUnit()" + ")");
					jassTextGenerator.println(sb.toString());

					sb.setLength(0);
					JassTextGeneratorUtil.indent(indent, sb);
					sb.append("if not ");
					sb.append(this.outer.condition
							.generateJassEquivalent(jassTextGenerator));
					sb.append(" then");
					jassTextGenerator.println(sb.toString());

					sb.setLength(0);
					JassTextGeneratorUtil.indent(indent + 1, sb);
					sb.append("return false");
					jassTextGenerator.println(sb.toString());

					sb.setLength(0);
					JassTextGeneratorUtil.indent(indent, sb);
					sb.append("endif");
					jassTextGenerator.println(sb.toString());
					}
}
