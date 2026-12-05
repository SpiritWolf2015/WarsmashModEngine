package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.destructable;
import com.etheller.warsmash.parsers.jass.JassTextGeneratorUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.parsers.jass.JassTextGenerator;
import com.etheller.warsmash.parsers.jass.JassTextGeneratorCallStmt;
import com.etheller.warsmash.parsers.jass.JassTextGeneratorStmt;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructableEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.floatcallbacks.ABFloatCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.locationcallbacks.ABLocationCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;

public class ABActionIterateDestructablesInRangeOfLocation implements ABAction {

	private static final Rectangle recycleRect = new Rectangle();

	private ABLocationCallback location;
	private ABFloatCallback range;
	List<ABAction> iterationActions;

	@Override
	public void runAction(final CSimulation game, final CUnit caster, final Map<String, Object> localStore,
			final int castId) {
		final AbilityPointTarget target = this.location.callback(game, caster, localStore, castId);
		final Float rangeVal = this.range.callback(game, caster, localStore, castId);

		recycleRect.set(target.getX() - rangeVal, target.getY() - rangeVal, rangeVal * 2, rangeVal * 2);
		game.getWorldCollision().enumDestructablesInRect(recycleRect, new ABActionIterateDestructablesInRangeOfLocationAnon202(this, castId, caster, game, localStore, rangeVal, target));
		localStore.remove(ABLocalStoreKeys.ENUMDESTRUCTABLE + castId);
	}

	@Override
	public void generateJassEquivalent(int indent, final JassTextGenerator jassTextGenerator) {
		final List<JassTextGeneratorStmt> modifiedActionList = new ArrayList<>(this.iterationActions);
		modifiedActionList.add(0, new ABActionIterateDestructablesInRangeOfLocationAnon201(this));
		final String iterationActionsName = jassTextGenerator.createAnonymousFunction(modifiedActionList,
				"DestsInRangeEnumActions");

		final StringBuilder sb = new StringBuilder();
		JassTextGeneratorUtil.indent(indent, sb);
		// TODO this BJ function uses <= range instead of < range
		sb.append("call EnumDestructablesInCircleBJ(" + this.range.generateJassEquivalent(jassTextGenerator) + ", "
				+ this.location.generateJassEquivalent(jassTextGenerator) + ", "
				+ jassTextGenerator.functionPointerByName(iterationActionsName) + ")");
		jassTextGenerator.println(sb.toString());

		sb.setLength(0);
		JassTextGeneratorUtil.indent(indent, sb);
		sb.append("call FlushChildLocalStore(" + jassTextGenerator.getTriggerLocalStore()
				+ ", AB_LOCAL_STORE_KEY_ENUMDESTRUCTABLE + I2S(" + jassTextGenerator.getCastId() + "))");
		jassTextGenerator.println(sb.toString());
	}

}
