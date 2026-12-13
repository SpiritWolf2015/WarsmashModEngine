package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import java.util.ArrayList;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackDamageTakenListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackDamageTakenModificationListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackDamageTakenModificationListenerDamageModResult;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackFinalDamageTakenModificationListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;

public class CUnitDamagePart1 {
	public float damage;
	public CUnit source;
	public float bonusDamage;
	public CSimulation simulation;
	public boolean isAttack;
	public String weaponSoundType;
	public boolean isRanged;
	public float trueDamage;
	public CDamageType damageType;
	public CAttackType attackType;
	public final CUnit outer;
	public CUnitDamagePart1(final CUnit outer, final float damage, final CUnit source, final float bonusDamage,
			final CSimulation simulation, final boolean isAttack, final boolean isRanged,
			final CAttackType attackType, final CDamageType damageType, final String weaponSoundType,
			final float trueDamage) {
		this.outer = outer;
		this.isAttack = isAttack;
		this.weaponSoundType = weaponSoundType;
		this.isRanged = isRanged;
		this.trueDamage = trueDamage;
		this.damageType = damageType;
		this.attackType = attackType;

		this.damage = damage;
		this.source = source;
		this.bonusDamage = bonusDamage;
		this.simulation = simulation;

	}

	public void run() {

		if (!this.outer.invulnerable) {

			final CUnitAttackDamageTakenModificationListenerDamageModResult result = new CUnitAttackDamageTakenModificationListenerDamageModResult(
					damage, bonusDamage);
			for (final CUnitAttackDamageTakenModificationListener listener : this.outer.damageTakenModificationListeners) {
				listener.onDamage(simulation, source, this.outer, isAttack, isRanged, attackType, damageType, result);
			}

			final float damageRatioFromArmorClass = simulation.getGameplayConstants().getDamageRatioAgainst(attackType,
					this.outer.getDefenseType());
			final float damageRatioFromDefense;
			final float defense = this.outer.currentDefense;
			if (damageType != CDamageType.NORMAL) {
				damageRatioFromDefense = 1.0f;
			} else if (defense >= 0) {
				damageRatioFromDefense = 1f - ((defense * simulation.getGameplayConstants().getDefenseArmor())
						/ (1 + (simulation.getGameplayConstants().getDefenseArmor() * defense)));
			} else {
				damageRatioFromDefense = 2f
						- (float) StrictMath.pow(1f - simulation.getGameplayConstants().getDefenseArmor(), -defense);
			}
			trueDamage = damageRatioFromArmorClass * damageRatioFromDefense * result.computeFinalDamage();

			for (final CUnitAttackFinalDamageTakenModificationListener listener : new ArrayList<>(
					this.outer.finalDamageTakenModificationListeners)) {
				trueDamage = listener.onDamage(simulation, source, this.outer, isAttack, isRanged, attackType, damageType,
						trueDamage);
			}

			final boolean wasAboveMax = this.outer.life > this.outer.maximumLife;
			this.outer.life -= trueDamage;
			if ((result.computeFinalDamage() < 0) && !wasAboveMax && (this.outer.life > this.outer.maximumLife)) {
				// 注意：wasAboveMax 用于那个诡异的生命汲取技能可超过上限汲取……
				// 说实话那机制本身就很疯狂，所以没测它是否生效
				// yet
				this.outer.life = this.outer.maximumLife;
			}
			this.outer.stateNotifier.lifeChanged();
		}
		for (final CUnitAttackDamageTakenListener listener : new ArrayList<>(this.outer.damageTakenListeners)) {
			listener.onDamage(simulation, source, this.outer, isAttack, isRanged, damageType, damage, bonusDamage,
					trueDamage);
		}
		simulation.unitDamageEvent(this.outer, weaponSoundType, this.outer.unitType.getArmorType());
	}
}
