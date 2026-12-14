package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityCategory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityDisableType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CWeaponType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuffType;

public class CUnitComputeUnitStatePart1 {
	public boolean isDisableAttack;
	public CSimulation game;
	public boolean isEthereal;
	public final CUnit outer;
	public CUnitComputeUnitStatePart1(final CUnit outer, final boolean isDisableAttack, final CSimulation game) {
		this.outer = outer;
		this.game = game;

		this.isDisableAttack = isDisableAttack;

	}

	public void run() {

								boolean isDisableMeleeAttack = false;
								boolean isDisableRangedAttack = false;
								boolean isDisableSpecialAttack = false;
								boolean isDisableSpells = false;
								isEthereal = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.DISABLE_ATTACK) {
										if (buff.getValue() != 0) {
											isDisableAttack = true;
										}
									}
									if (buff.getBuffType() == StateModBuffType.DISABLE_MELEE_ATTACK) {
										if (buff.getValue() != 0) {
											isDisableMeleeAttack = true;
										}
									}
									if (buff.getBuffType() == StateModBuffType.DISABLE_RANGED_ATTACK) {
										if (buff.getValue() != 0) {
											isDisableRangedAttack = true;
										}
									}
									if (buff.getBuffType() == StateModBuffType.DISABLE_SPECIAL_ATTACK) {
										if (buff.getValue() != 0) {
											isDisableSpecialAttack = true;
										}
									}
									if (buff.getBuffType() == StateModBuffType.DISABLE_SPELLS) {
										if (buff.getValue() != 0) {
											isDisableSpells = true;
										}
									}
									if (buff.getBuffType() == StateModBuffType.ETHEREAL) {
										if (buff.getValue() != 0) {
											isEthereal = true;
										}
									}
								}
					//			CAbility attack = this.outer.getFirstAbilityOfType(CAbilityAttack.class);
					//			if (attack != null) {
					//				attack.setDisabled(isDisableAttack, CAbilityDisableType.ATTACKDISABLED);
					//			}
								for (final CAbility ability : this.outer.abilities) {
									if (((isDisableAttack || isEthereal) && (ability.getAbilityCategory() == CAbilityCategory.ATTACK))
											|| (isDisableSpells && (ability.getAbilityCategory() == CAbilityCategory.SPELL)
													&& !ability.isPhysical())
											|| (isEthereal && ability.isPhysical()
													&& ((ability.getAbilityCategory() == CAbilityCategory.SPELL)
															|| (ability.getAbilityCategory() == CAbilityCategory.CORE)))) {
										ability.setDisabled(true, CAbilityDisableType.ATTACKDISABLED);
									} else {
										ability.setDisabled(false, CAbilityDisableType.ATTACKDISABLED);
									}
								}
								final List<CUnitAttack> newAttackList = new ArrayList<CUnitAttack>();
								for (int i = 0; i < this.outer.unitSpecificAttacks.size(); i++) {
									final CUnitAttack attack = this.outer.unitSpecificAttacks.get(i);
									if (((this.outer.getUnitType().getAttacksEnabled() & (i + 1)) != 0) && !isDisableAttack
											&& (!isDisableMeleeAttack || !attack.getWeaponType().equals(CWeaponType.NORMAL))
											&& (!isDisableRangedAttack || attack.getWeaponType().equals(CWeaponType.NORMAL))
											&& (!isDisableSpecialAttack || !((attack.getTargetsAllowed().size() == 1)
													&& attack.getTargetsAllowed().equals(EnumSet.of(CTargetType.TREE))))) {
										newAttackList.add(attack);
									}

								}
								this.outer.setUnitSpecificCurrentAttacks(newAttackList);
								this.outer.notifyAttacksChanged();
								this.outer.checkDisabledAbilities(game, isDisableAttack);
	}
}
