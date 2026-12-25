package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.combat;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityCategory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.AbstractGenericAliasedAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorAttackListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListenerPriority;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;

/** 职责：自动施法箭能力，承载命令卡开关并在仿真攻击链上按等级数值附加每箭伤害与法力消耗。
 * 数值由 CAbilityTypeColdArrows.setLevel 从 DataA / Cost 字段传入，不在此类硬编码。 */
public class CAbilityColdArrows extends AbstractGenericAliasedAbility {
	private boolean autoCastActive;
	private float damage;
	private int manaCost;
	private CAutocastArrowDamageListener listener;

	public CAbilityColdArrows(final War3ID rawcode, final War3ID code, final int handleId) {
		super(handleId, code, rawcode);
	}

	/** 设置该等级的每箭额外伤害与法力消耗，升级时由能力类型调用，保证数值随技能等级变化。 */
	public void setArrowData(final float damage, final int manaCost) {
		this.damage = damage;
		this.manaCost = manaCost;
	}

	public float getArrowDamage() {
		return this.damage;
	}

	public int getArrowManaCost() {
		return this.manaCost;
	}

	@Override
	protected void innerCheckCanUse(final CSimulation game, final CUnit unit, final int orderId,
			final AbilityActivationReceiver receiver) {
		receiver.useOk();
	}

	@Override
	public void checkCanTarget(final CSimulation game, final CUnit unit, final int orderId, final CWidget target,
			final AbilityTargetCheckReceiver<CWidget> receiver) {
		if (orderId == OrderIds.coldarrowstarg) {
			receiver.targetOk(target);
		} else {
			receiver.orderIdNotAccepted();
		}
	}

	@Override
	public void checkCanTarget(final CSimulation game, final CUnit unit, final int orderId,
			final AbilityPointTarget target, final AbilityTargetCheckReceiver<AbilityPointTarget> receiver) {
		receiver.orderIdNotAccepted();
	}

	@Override
	public void checkCanTargetNoTarget(final CSimulation game, final CUnit unit, final int orderId,
			final AbilityTargetCheckReceiver<Void> receiver) {
		if ((orderId == OrderIds.coldarrows) || (orderId == OrderIds.uncoldarrows)) {
			receiver.targetOk(null);
		} else {
			receiver.orderIdNotAccepted();
		}
	}

	public boolean isAutoCastActive() {
		return this.autoCastActive;
	}

	@Override
	public <T> T visit(final CAbilityVisitor<T> visitor) {
		return visitor.accept(this);
	}

	/** 挂载自动施法箭的攻击前伤害监听器，开关状态由同一能力实例判定。 */
	@Override
	public void onAdd(final CSimulation game, final CUnit unit) {
		this.listener = new CAutocastArrowDamageListener(this);
		unit.addPreDamageListener(CUnitAttackPreDamageListenerPriority.STACKING, this.listener);
	}

	/** 移除监听器，避免能力被移除后仍对攻击生效。 */
	@Override
	public void onRemove(final CSimulation game, final CUnit unit) {
		if (this.listener != null) {
			unit.removePreDamageListener(CUnitAttackPreDamageListenerPriority.STACKING, this.listener);
			this.listener = null;
		}
	}

	@Override
	public void onTick(final CSimulation game, final CUnit unit) {
	}

	@Override
	public boolean checkBeforeQueue(final CSimulation game, final CUnit caster, final int orderId,
			final AbilityTarget target) {
		if ((orderId == OrderIds.coldarrows) || (orderId == OrderIds.uncoldarrows)) {
			this.autoCastActive = !this.autoCastActive;
			return false;
		} else {
			return true;
		}
	}

	@Override
	public CBehavior begin(final CSimulation game, final CUnit caster, final int orderId, final CWidget target) {
		CBehavior behavior = null;
		for (final CUnitAttack attack : caster.getCurrentAttacks()) {
			if (target.canBeTargetedBy(game, caster, attack.getTargetsAllowed())) {
				behavior = caster.getAttackBehavior().reset(game, OrderIds.coldarrowstarg, attack, target, false,
						CBehaviorAttackListener.DO_NOTHING);
				break;
			}
		}
		if (behavior != null) {
			return behavior;
		}
		return caster.pollNextOrderBehavior(game);
	}

	@Override
	public CBehavior begin(final CSimulation game, final CUnit caster, final int orderId,
			final AbilityPointTarget point) {
		return caster.pollNextOrderBehavior(game);
	}

	@Override
	public CBehavior beginNoTarget(final CSimulation game, final CUnit caster, final int orderId) {
		return caster.pollNextOrderBehavior(game);
	}

	@Override
	public void onCancelFromQueue(final CSimulation game, final CUnit unit, final int orderId) {
	}

	@Override
	public void onDeath(final CSimulation game, final CUnit cUnit) {
	}

	@Override
	public boolean isPhysical() {
		return false;
	}

	@Override
	public boolean isUniversal() {
		return false;
	}

	@Override
	public CAbilityCategory getAbilityCategory() {
		return CAbilityCategory.SPELL;
	}
}
