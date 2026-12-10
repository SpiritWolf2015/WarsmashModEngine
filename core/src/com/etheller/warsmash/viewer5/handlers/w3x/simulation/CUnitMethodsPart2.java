package com.etheller.warsmash.viewer5.handlers.w3x.simulation;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CWeaponType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultThornsListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuffType;

public class CUnitMethodsPart2 {
	public final CUnit outer;
	public CUnitMethodsPart2(final CUnit outer) {
		this.outer = outer;
	}

	public void run(final NonStackingStatBuffType type) {
		for (final NonStackingStatBuffType t : NonStackingStatBuffType.values()) {
			if (this.outer.nonStackingBuffs.get(t) == null) { this.outer.nonStackingBuffs.put(t, new HashMap<>()); } }

		Map<String, List<NonStackingStatBuff>> buffKeyMap = new HashMap<>(); {
			final Object _sw1 = type;
			final boolean _swMatched1 = ((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ALLATK")) || (((Enum<?>) _sw1).name().equals("ALLATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ATKSPD"))) || ((((Enum<?>) _sw1).name().equals("HPSTEAL"))) || ((((Enum<?>) _sw1).name().equals("THORNS"))) || ((((Enum<?>) _sw1).name().equals("THORNSPCT"))) || ((((Enum<?>) _sw1).name().equals("MAXHPPCT")) || (((Enum<?>) _sw1).name().equals("MAXHP"))) || ((((Enum<?>) _sw1).name().equals("MAXMPPCT")) || (((Enum<?>) _sw1).name().equals("MAXMP")));
			do {
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT")))) {

								this.outer.currentDefenseDisplay = this.outer.unitType.getDefense() + this.outer.agilityDefensePermanentBonus
										+ this.outer.permanentDefenseBonus;
										final CUnitComputeDerivedFieldsPart15 _s45h = new CUnitComputeDerivedFieldsPart15(this.outer, buffKeyMap);
_s45h.run();
CUnitComputeDerivedFieldsPart9 _s45e1 = _s45h._s45e1;
if (_s45e1.s45Broken) { break; }
if (_s45e1.s45Continued) { continue; }


				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT")))) {

								float totalNSHPGenBuff = 0;final CUnitComputeDerivedFieldsPart12 _s45h3 = new CUnitComputeDerivedFieldsPart12(
									this.outer, totalNSHPGenBuff, buffKeyMap);
_s45h3.run();
CUnitComputeDerivedFieldsPart3 _s45e1 = _s45h3._s45e;
if (_s45e1.s45Broken) { break; }
if (_s45e1.s45Continued) { continue; }
if (_s45e1.s45Broken) { break; }
if (_s45e1.s45Continued) { continue; }


				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT")))) {

								float totalNSMPGenBuff = 0;
								final CUnitComputeDerivedFieldsPart1 _s45e2 = new CUnitComputeDerivedFieldsPart1(this.outer, totalNSMPGenBuff);
_s45e2.run();
buffKeyMap = _s45e2.buffKeyMap;
if (_s45e2.s45Broken) { break; }
if (_s45e2.s45Continued) { continue; }


				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD")))) {

								float totalNSMvSpdBuff = 0;final CUnitComputeDerivedFieldsPart11 _s45e3 = new CUnitComputeDerivedFieldsPart11(
									this.outer, totalNSMvSpdBuff, buffKeyMap);
_s45e3.run();
if (_s45e3.s45Broken) { break; }
if (_s45e3.s45Continued) { continue; }


				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT")))) {

								for (final CUnitAttack attack : this.outer.getUnitSpecificAttacks()) {
									if ((attack.getWeaponType() != null) && (attack.getWeaponType() == CWeaponType.NORMAL)) {
										attack.setNonStackingFlatBuffs(this.outer.nonStackingBuffs.get(NonStackingStatBuffType.MELEEATK));
										attack.setNonStackingPctBuffs(this.outer.nonStackingBuffs.get(NonStackingStatBuffType.MELEEATKPCT));
										attack.computeDerivedFields();
									}
								}
								this.outer.notifyAttacksChanged();
								break;

				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT")))) {

								for (final CUnitAttack attack : this.outer.getUnitSpecificAttacks()) {
									if ((attack.getWeaponType() != null) && (attack.getWeaponType() != CWeaponType.NORMAL)) {
										attack.setNonStackingFlatBuffs(this.outer.nonStackingBuffs.get(NonStackingStatBuffType.RNGDATK));
										attack.setNonStackingPctBuffs(this.outer.nonStackingBuffs.get(NonStackingStatBuffType.RNGDATKPCT));
										attack.computeDerivedFields();
									}
								}
								this.outer.notifyAttacksChanged();
								break;

				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ALLATK")) || (((Enum<?>) _sw1).name().equals("ALLATKPCT")))) {

								for (final CUnitAttack attack : this.outer.getUnitSpecificAttacks()) {
									if ((attack.getWeaponType() != null) && (attack.getWeaponType() == CWeaponType.NORMAL)) {
										attack.setNonStackingFlatBuffs(this.outer.nonStackingBuffs.get(NonStackingStatBuffType.MELEEATK));
										attack.setNonStackingPctBuffs(this.outer.nonStackingBuffs.get(NonStackingStatBuffType.MELEEATKPCT));
										attack.computeDerivedFields();
									}
								}
								for (final CUnitAttack attack : this.outer.getUnitSpecificAttacks()) {
									if ((attack.getWeaponType() != null) && (attack.getWeaponType() != CWeaponType.NORMAL)) {
										attack.setNonStackingFlatBuffs(this.outer.nonStackingBuffs.get(NonStackingStatBuffType.RNGDATK));
										attack.setNonStackingPctBuffs(this.outer.nonStackingBuffs.get(NonStackingStatBuffType.RNGDATKPCT));
										attack.computeDerivedFields();
									}
								}
								this.outer.notifyAttacksChanged();
								break;

				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ALLATK")) || (((Enum<?>) _sw1).name().equals("ALLATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ATKSPD")))) {

								float totalNSAtkSpdBuff = 0;
								buffKeyMap = this.outer.nonStackingBuffs.get(NonStackingStatBuffType.ATKSPD);
								for (final String key : buffKeyMap.keySet()) {
									Float buffForKey = null;
									for (final NonStackingStatBuff buff : buffKeyMap.get(key)) {
										if (buffForKey == null) {
											buffForKey = buff.getValue();
										} else {
											if (key.equals(NonStackingStatBuff.ALLOW_STACKING_KEY)) {
												buffForKey += buff.getValue();
											} else {
												buffForKey = Math.max(buffForKey, buff.getValue());
											}
										}
									}
									if (buffForKey == null) {
										continue;
									}
									totalNSAtkSpdBuff += buffForKey;
								}
								for (final CUnitAttack attack : this.outer.getUnitSpecificAttacks()) {
									attack.setAttackSpeedModifier(totalNSAtkSpdBuff);
								}
								this.outer.notifyAttacksChanged();
								break;

				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ALLATK")) || (((Enum<?>) _sw1).name().equals("ALLATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ATKSPD"))) || ((((Enum<?>) _sw1).name().equals("HPSTEAL")))) {

								float totalNSVampBuff = 0;final CUnitComputeDerivedFieldsPart13 _s45e4 = new CUnitComputeDerivedFieldsPart13(
									this.outer, totalNSVampBuff, buffKeyMap);
_s45e4.run();
if (_s45e4.s45Broken) { break; }
if (_s45e4.s45Continued) { continue; }


				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ALLATK")) || (((Enum<?>) _sw1).name().equals("ALLATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ATKSPD"))) || ((((Enum<?>) _sw1).name().equals("HPSTEAL"))) || ((((Enum<?>) _sw1).name().equals("THORNS")))) {

								float totalNSThornsBuff = 0;
								buffKeyMap = this.outer.nonStackingBuffs.get(NonStackingStatBuffType.THORNS);
								for (final String key : buffKeyMap.keySet()) {
									Float buffForKey = null;
									for (final NonStackingStatBuff buff : buffKeyMap.get(key)) {
										if (buffForKey == null) {
											buffForKey = buff.getValue();
										} else {
											if (key.equals(NonStackingStatBuff.ALLOW_STACKING_KEY)) {
												buffForKey += buff.getValue();
											} else {
												buffForKey = Math.max(buffForKey, buff.getValue());
											}
										}
									}
									if (buffForKey == null) {
										continue;
									}
									totalNSThornsBuff += buffForKey;
								}
								if (this.outer.flatThornsListener != null) {
									this.outer.flatThornsListener.setAmount(totalNSThornsBuff);
								} else {
									this.outer.flatThornsListener = new CUnitDefaultThornsListener(false, totalNSThornsBuff);
									this.outer.addDamageTakenListener(this.outer.flatThornsListener);
								}
								break;

				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ALLATK")) || (((Enum<?>) _sw1).name().equals("ALLATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ATKSPD"))) || ((((Enum<?>) _sw1).name().equals("HPSTEAL"))) || ((((Enum<?>) _sw1).name().equals("THORNS"))) || ((((Enum<?>) _sw1).name().equals("THORNSPCT")))) {

								float totalNSThornsPctBuff = 0;
								buffKeyMap = this.outer.nonStackingBuffs.get(NonStackingStatBuffType.THORNSPCT);
								for (final String key : buffKeyMap.keySet()) {
									Float buffForKey = null;
									for (final NonStackingStatBuff buff : buffKeyMap.get(key)) {
										if (buffForKey == null) {
											buffForKey = buff.getValue();
										} else {
											if (key.equals(NonStackingStatBuff.ALLOW_STACKING_KEY)) {
												buffForKey += buff.getValue();
											} else {
												buffForKey = Math.max(buffForKey, buff.getValue());
											}
										}
									}
									if (buffForKey == null) {
										continue;
									}
									totalNSThornsPctBuff += buffForKey;
								}
								if (this.outer.percentThornsListener != null) {
									this.outer.percentThornsListener.setAmount(totalNSThornsPctBuff);
								} else {
									this.outer.percentThornsListener = new CUnitDefaultThornsListener(true, totalNSThornsPctBuff);
									this.outer.addDamageTakenListener(this.outer.percentThornsListener);
								}
								break;

				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ALLATK")) || (((Enum<?>) _sw1).name().equals("ALLATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ATKSPD"))) || ((((Enum<?>) _sw1).name().equals("HPSTEAL"))) || ((((Enum<?>) _sw1).name().equals("THORNS"))) || ((((Enum<?>) _sw1).name().equals("THORNSPCT"))) || ((((Enum<?>) _sw1).name().equals("MAXHPPCT")) || (((Enum<?>) _sw1).name().equals("MAXHP")))) {

								float totalNSMaxHPBuff = 0;final CUnitComputeDerivedFieldsPart5 _s45e5 = new CUnitComputeDerivedFieldsPart5(
									this.outer, totalNSMaxHPBuff, buffKeyMap);
_s45e5.run();
buffKeyMap = _s45e5.buffKeyMap;
if (_s45e5.s45Broken) { break; }
if (_s45e5.s45Continued) { continue; }
if (_s45e5.s45Broken) { break; }
if (_s45e5.s45Continued) { continue; }


				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ALLATK")) || (((Enum<?>) _sw1).name().equals("ALLATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ATKSPD"))) || ((((Enum<?>) _sw1).name().equals("HPSTEAL"))) || ((((Enum<?>) _sw1).name().equals("THORNS"))) || ((((Enum<?>) _sw1).name().equals("THORNSPCT"))) || ((((Enum<?>) _sw1).name().equals("MAXHPPCT")) || (((Enum<?>) _sw1).name().equals("MAXHP"))) || ((((Enum<?>) _sw1).name().equals("MAXMPPCT")) || (((Enum<?>) _sw1).name().equals("MAXMP")))) {

								float totalNSMaxMPBuff = 0;final CUnitComputeDerivedFieldsPart7 _s45e6 = new CUnitComputeDerivedFieldsPart7(
									this.outer, totalNSMaxMPBuff, buffKeyMap);
_s45e6.run();
buffKeyMap = _s45e6.buffKeyMap;
if (_s45e6.s45Broken) { break; }
if (_s45e6.s45Continued) { continue; }
if (_s45e6.s45Continued) { continue; }


				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ALLATK")) || (((Enum<?>) _sw1).name().equals("ALLATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ATKSPD"))) || ((((Enum<?>) _sw1).name().equals("HPSTEAL"))) || ((((Enum<?>) _sw1).name().equals("THORNS"))) || ((((Enum<?>) _sw1).name().equals("THORNSPCT"))) || ((((Enum<?>) _sw1).name().equals("MAXHPPCT")) || (((Enum<?>) _sw1).name().equals("MAXHP"))) || ((((Enum<?>) _sw1).name().equals("MAXMPPCT")) || (((Enum<?>) _sw1).name().equals("MAXMP"))) || !_swMatched1) {

								break;

				}
			}
			while (false
			);
		}

	}
}
