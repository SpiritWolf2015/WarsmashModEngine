package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.alchemist;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbstractCAbilityTypeDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ResourceType;

/** 职责：炼金术士「转化」，投射物命中后击杀目标并按 SLK 系数返还金币与木材；移植时省略了原版的等级上限判定之外的存档序列化。 */
public class CAbilityTransmute extends CAbilityTargetSpellBase {
	private float goldFactor;
	private float lumberFactor;
	private int maximumLevel;
	private float projectileSpeed;
	private boolean projectileHomingEnabled;
	private War3ID buffId;

	public CAbilityTransmute(final int handleId, final War3ID alias) {
		super(handleId, alias);
	}

	@Override
	public int getBaseOrderId() {
		return OrderIds.transmute;
	}

	@Override
	public void populateData(final GameObject worldEditorAbility, final int level) {
		this.goldFactor = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_A + level, 0);
		this.lumberFactor = worldEditorAbility.getFieldAsFloat(AbilityFields.DATA_B + level, 0);
		this.maximumLevel = worldEditorAbility.getFieldAsInteger(AbilityFields.DATA_C + level, 0);
		this.projectileSpeed = worldEditorAbility.getFieldAsFloat(AbilityFields.PROJECTILE_SPEED, 0);
		this.projectileHomingEnabled = worldEditorAbility
				.getFieldAsBoolean(AbilityFields.PROJECTILE_HOMING_ENABLED, 0);
		this.buffId = AbstractCAbilityTypeDefinition.getBuffId(worldEditorAbility, level);
	}

	@Override
	protected void innerCheckCanTargetSpell(final CSimulation game, final CUnit unit, final int orderId,
			final CWidget target, final AbilityTargetCheckReceiver<CWidget> receiver) {
		final CUnit targetUnit = target.visit(AbilityTargetVisitor.UNIT);
		if (targetUnit == null) {
			receiver.targetCheckFailed(CommandStringErrorKeys.MUST_TARGET_A_UNIT_WITH_THIS_ACTION);
		} else if (targetUnit.getUnitType().getLevel() > this.maximumLevel) {
			receiver.targetCheckFailed(CommandStringErrorKeys.THAT_CREATURE_IS_TOO_POWERFUL);
		} else {
			receiver.targetOk(target);
		}
	}

	@Override
	public boolean doEffect(final CSimulation simulation, final CUnit caster, final AbilityTarget target) {
		final CUnit targetUnit = target.visit(AbilityTargetVisitor.UNIT);
		if (targetUnit == null) {
			return false;
		}
		simulation.createProjectile(caster, getAlias(), caster.getX(), caster.getY(),
				(float) caster.angleTo(targetUnit), this.projectileSpeed, this.projectileHomingEnabled, targetUnit,
				new CTransmuteProjectileListener(this, caster));
		return false;
	}

	/** 按 SLK 系数把目标单位的造价折算为金币与木材返还给施法者，并在击杀前播放特效；不产生赏金与经验。 */
	public void transmute(final CSimulation simulation, final CUnit caster, final CUnit unit) {
		final int gold = (int) (unit.getUnitType().getGoldCost() * this.goldFactor);
		final int lumber = (int) (unit.getUnitType().getLumberCost() * this.lumberFactor);
		simulation.createTemporarySpellEffectOnUnit(unit, this.buffId, CEffectType.SPECIAL);
		unit.kill(simulation);
		final CPlayer player = simulation.getPlayer(caster.getPlayerIndex());
		if (gold > 0) {
			player.addGold(gold);
			simulation.unitGainResourceEvent(unit, player.getId(), ResourceType.GOLD, gold);
		}
		if (lumber > 0) {
			player.addLumber(lumber);
			simulation.unitGainResourceEvent(unit, player.getId(), ResourceType.LUMBER, lumber);
		}
	}
}
