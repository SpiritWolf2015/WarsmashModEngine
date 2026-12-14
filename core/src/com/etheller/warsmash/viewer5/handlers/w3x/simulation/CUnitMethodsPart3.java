package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultEtherealDamageModListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultMagicImmuneDamageModListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuffType;

public class CUnitMethodsPart3 {
	public final CUnit outer;
	public CUnitMethodsPart3(final CUnit outer) {
		this.outer = outer;
	}

	public void run(final CSimulation game, final StateModBuffType type) {

				{
			final Object _sw76 = type;
			final boolean _swMatched76 = ((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_BUILDING_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("INVULNERABLE"))) || ((((Enum<?>) _sw76).name().equals("DETECTOR"))) || ((((Enum<?>) _sw76).name().equals("INVISIBLE")) || (((Enum<?>) _sw76).name().equals("DETECTED")));
			computeState: {
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK"))
						|| (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK"))
						|| (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK"))
						|| (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK"))
						|| (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS"))
						|| (((Enum<?>) _sw76).name().equals("ETHEREAL")))) {

								boolean isDisableAttack = false;
								final CUnitComputeUnitStatePart1 _s45h1 = new CUnitComputeUnitStatePart1(this.outer, isDisableAttack, game);
_s45h1.run();
boolean isEthereal = _s45h1.isEthereal;

								if (isEthereal) {
									if (!this.outer.damageTakenModificationListeners.contains(CUnitDefaultEtherealDamageModListener.INSTANCE)) {
										this.outer.addDamageTakenModificationListener(CUnitDefaultEtherealDamageModListener.INSTANCE);
									}
									game.changeUnitVertexColor(this.outer, RenderUnit.ETHEREAL);
								} else {
									if (this.outer.damageTakenModificationListeners.contains(CUnitDefaultEtherealDamageModListener.INSTANCE)) {
										this.outer.removeDamageTakenModificationListener(CUnitDefaultEtherealDamageModListener.INSTANCE);
										game.changeUnitVertexColor(this.outer, RenderUnit.DEFAULT);
									}
								}
								break computeState;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK")))) {

								boolean isDisableAutoAttack = false;new CUnitComputeUnitStatePart5(this.outer, isDisableAutoAttack).run();
								break computeState;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST")))) {

								boolean isDisableAutoCast = false;new CUnitComputeUnitStatePart6(this.outer, isDisableAutoCast).run();
								break computeState;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY")))) {

								boolean isDisableAssistAlly = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.DISABLE_ASSIST_ALLY) {
										if (buff.getValue() != 0) {
											isDisableAssistAlly = true;
										}
									}
								}
								this.outer.assistAlly = !isDisableAssistAlly;
								break computeState;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE")))) {

								boolean isMagicImmune = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.MAGIC_IMMUNE) {
										if (buff.getValue() != 0) {
											isMagicImmune = true;
										}
									}
								}
								this.outer.setMagicImmune(isMagicImmune);
								if (isMagicImmune) {
									if (!this.outer.finalDamageTakenModificationListeners
											.contains(CUnitDefaultMagicImmuneDamageModListener.INSTANCE)) {
										this.outer.addFinalDamageTakenModificationListener(CUnitDefaultMagicImmuneDamageModListener.INSTANCE);
									}
								} else {
									if (this.outer.finalDamageTakenModificationListeners
											.contains(CUnitDefaultMagicImmuneDamageModListener.INSTANCE)) {
										this.outer.removeFinalDamageTakenModificationListener(CUnitDefaultMagicImmuneDamageModListener.INSTANCE);
									}
								}
								break computeState;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE")))) {

								boolean isMorphImmune = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.MORPH_IMMUNE) {
										if (buff.getValue() != 0) {
											isMorphImmune = true;
										}
									}
								}
								this.outer.morphImmune = isMorphImmune;
								break computeState;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT")))) {

								boolean isResistant = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.RESISTANT) {
										if (buff.getValue() != 0) {
											isResistant = true;
										}
									}
								}
								this.outer.resistant = isResistant;
								break computeState;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN")))) {

								boolean isSleeping = false;
								final CUnitComputeUnitStatePart4 _s45e1 = new CUnitComputeUnitStatePart4(this.outer, isSleeping, game);
_s45e1.run();
if (_s45e1.s45Broken) { break computeState; }


				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED")))) {

								boolean isSnared = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.SNARED) {
										if (buff.getValue() != 0) {
											isSnared = true;
										}
									}
								}
								if (isSnared) {
									this.outer.setFlyHeight(0);
									this.outer.moveDisabled = true;
								} else {
									if (this.outer.moveDisabled) {
										this.outer.setFlyHeight(this.outer.unitType.getDefaultFlyingHeight());
										this.outer.moveDisabled = false;
									}
								}
								break computeState;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION")))) {

								boolean isDisableCollision = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.DISABLE_UNIT_COLLISION) {
										if (buff.getValue() != 0) {
											isDisableCollision = true;
										}
									}
								}
								if (isDisableCollision) {
									if (!this.outer.noUnitCollision) {
										this.outer.noUnitCollision = true;
									}
								} else {
									if (this.outer.noUnitCollision) {
										this.outer.noUnitCollision = false;
									}
								}
								break computeState;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_BUILDING_COLLISION")))) {

								boolean isDisableBuildCollision = false;
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.DISABLE_BUILDING_COLLISION) {
										if (buff.getValue() != 0) {
											isDisableBuildCollision = true;
										}
									}
								}
								if (isDisableBuildCollision) {
									if (!this.outer.noBuildingCollision) {
										this.outer.noBuildingCollision = true;
									}
								} else {
									if (this.outer.noBuildingCollision) {
										this.outer.noBuildingCollision = false;
									}
								}
								break computeState;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_BUILDING_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("INVULNERABLE")))) {

								boolean isInvuln = false;new CUnitComputeUnitStatePart3(this.outer, isInvuln).run();
								break computeState;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_BUILDING_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("INVULNERABLE"))) || ((((Enum<?>) _sw76).name().equals("DETECTOR")))) {

								this.outer.detectorLevels.clear();
								for (final StateModBuff buff : this.outer.stateModBuffs) {
									if (buff.getBuffType() == StateModBuffType.DETECTOR) {
										if (buff.getValue() != 0) {
											this.outer.detectorLevels.add((int) buff.getValue());
										}
									}
								}
								break computeState;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_BUILDING_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("INVULNERABLE"))) || ((((Enum<?>) _sw76).name().equals("DETECTOR"))) || ((((Enum<?>) _sw76).name().equals("INVISIBLE")) || (((Enum<?>) _sw76).name().equals("DETECTED")))) {

								byte invisLevels = 0;new CUnitComputeUnitStatePart2(this.outer, invisLevels).run();
								break computeState;

				}
				if (((((Enum<?>) _sw76).name().equals("DISABLE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_MELEE_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_RANGED_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPECIAL_ATTACK")) || (((Enum<?>) _sw76).name().equals("DISABLE_SPELLS")) || (((Enum<?>) _sw76).name().equals("ETHEREAL"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_ATTACK"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_AUTO_CAST"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_ASSIST_ALLY"))) || ((((Enum<?>) _sw76).name().equals("MAGIC_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("MORPH_IMMUNE"))) || ((((Enum<?>) _sw76).name().equals("RESISTANT"))) || ((((Enum<?>) _sw76).name().equals("SLEEPING")) || (((Enum<?>) _sw76).name().equals("STUN"))) || ((((Enum<?>) _sw76).name().equals("SNARED"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_UNIT_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("DISABLE_BUILDING_COLLISION"))) || ((((Enum<?>) _sw76).name().equals("INVULNERABLE"))) || ((((Enum<?>) _sw76).name().equals("DETECTOR"))) || ((((Enum<?>) _sw76).name().equals("INVISIBLE")) || (((Enum<?>) _sw76).name().equals("DETECTED"))) || !_swMatched76) {

								break computeState;

				}
			}
		}

	}
}
