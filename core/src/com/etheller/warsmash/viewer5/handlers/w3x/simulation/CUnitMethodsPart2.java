package com.etheller.warsmash.viewer5.handlers.w3x.simulation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.IntIntMap;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.scope.trigger.Trigger;
import com.etheller.warsmash.parsers.jass.scope.CommonTriggerExecutionScope;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SequenceUtils;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.MovementType;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingFlags;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGridRemovablePathingMapInstance;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitStateNotifier;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityCategory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityDisableType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.GetAbilityByRawcodeVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.autocast.AutocastType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.autocast.CAutocastAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityBuildInProgress;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.cargohold.CAbilityCargoHold;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.AbilityGenericSingleIconPassiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CLevelingAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.harvest.CAbilityHarvest;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero.CAbilityHero;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.inventory.CAbilityInventory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.item.shop.CAbilityNeutralBuilding;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.listeners.CUnitAbilityEffectReactionListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityGoldMinable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityOverlayedMine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.nightelf.root.CAbilityRoot;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABGenericTimedBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.buff.ABTimedTickingPausedBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.BehaviorAbilityVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.BehaviorTargetUnitVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorAttackListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorAttackMove;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorBoardTransport;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorFollow;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorHoldPosition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorMove;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorPatrol;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorStop;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehaviorStun;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CRangedBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.build.AbilityDisableWhileUpgradingVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.harvest.CBehaviorReturnResources;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CDefenseType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CRegenType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CWeaponType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackDamageTakenListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackDamageTakenModificationListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackDamageTakenModificationListenerDamageModResult;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackEvasionListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackFinalDamageTakenModificationListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPostDamageListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitAttackPreDamageListenerPriority;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDeathReplacementEffect;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDeathReplacementEffectPriority;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDeathReplacementResult;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDeathReplacementStacking;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultAccuracyCheckListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultEtherealDamageModListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultLifestealListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultMagicImmuneDamageModListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultSleepListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.listeners.CUnitDefaultThornsListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAttackProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.listeners.CUnitAbilityProjReactionListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.listeners.CUnitAttackProjReactionListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrderNoTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrderTargetPoint;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrderTargetWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CAllianceType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerState;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CPlayerFogOfWar;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CUnitAttackVisionFogModifier;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CUnitDeathVisionFogModifier;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.region.CRegion;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.region.CRegionEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.region.CRegionManager;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.state.CUnitState;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.JassGameEventsWar3;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CFogState;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.CUnitBehaviorChangeListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.CUnitTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.CWidgetEvent;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingFx;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuffType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.StateModBuffType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ResourceType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponent;

public class CUnitMethodsPart2 {
	public final CUnit outer;
	public CUnitMethodsPart2(final CUnit outer) {
		this.outer = outer;
	}

	public void run(final NonStackingStatBuffType type) {

		Map<String, List<NonStackingStatBuff>> buffKeyMap = null;
				{
			final Object _sw1 = type;
			final boolean _swMatched1 = ((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ALLATK")) || (((Enum<?>) _sw1).name().equals("ALLATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ATKSPD"))) || ((((Enum<?>) _sw1).name().equals("HPSTEAL"))) || ((((Enum<?>) _sw1).name().equals("THORNS"))) || ((((Enum<?>) _sw1).name().equals("THORNSPCT"))) || ((((Enum<?>) _sw1).name().equals("MAXHPPCT")) || (((Enum<?>) _sw1).name().equals("MAXHP"))) || ((((Enum<?>) _sw1).name().equals("MAXMPPCT")) || (((Enum<?>) _sw1).name().equals("MAXMP")));
			do {
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT")))) {

								this.outer.currentDefenseDisplay = this.outer.unitType.getDefense() + this.outer.agilityDefensePermanentBonus
										+ this.outer.permanentDefenseBonus;final CUnitComputeDerivedFieldsPart15 _s45h = new CUnitComputeDerivedFieldsPart15(this.outer, buffKeyMap);
_s45h.run();
CUnitComputeDerivedFieldsPart9 _s45e1 = _s45h._s45e1;
if (_s45e1.s45Broken) { break; }
if (_s45e1.s45Continued) { continue; }


				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT")))) {

								float totalNSHPGenBuff = 0;final CUnitComputeDerivedFieldsPart12 _s45h3 = new CUnitComputeDerivedFieldsPart12(this.outer, totalNSHPGenBuff, buffKeyMap);
_s45h3.run();
CUnitComputeDerivedFieldsPart3 _s45e1 = _s45h3._s45e;
if (_s45e1.s45Broken) { break; }
if (_s45e1.s45Continued) { continue; }
if (_s45e1.s45Broken) { break; }
if (_s45e1.s45Continued) { continue; }


				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT")))) {

								float totalNSMPGenBuff = 0;final CUnitComputeDerivedFieldsPart1 _s45e2 = new CUnitComputeDerivedFieldsPart1(this.outer, totalNSMPGenBuff);
_s45e2.run();
buffKeyMap = _s45e2.buffKeyMap;
if (_s45e2.s45Broken) { break; }
if (_s45e2.s45Continued) { continue; }


				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD")))) {

								float totalNSMvSpdBuff = 0;final CUnitComputeDerivedFieldsPart11 _s45e3 = new CUnitComputeDerivedFieldsPart11(this.outer, totalNSMvSpdBuff, buffKeyMap);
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
										}
										else {
											if (key.equals(NonStackingStatBuff.ALLOW_STACKING_KEY)) {
												buffForKey += buff.getValue();
											}
											else {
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

								float totalNSVampBuff = 0;final CUnitComputeDerivedFieldsPart13 _s45e4 = new CUnitComputeDerivedFieldsPart13(this.outer, totalNSVampBuff, buffKeyMap);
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
										}
										else {
											if (key.equals(NonStackingStatBuff.ALLOW_STACKING_KEY)) {
												buffForKey += buff.getValue();
											}
											else {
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
								}
								else {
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
										}
										else {
											if (key.equals(NonStackingStatBuff.ALLOW_STACKING_KEY)) {
												buffForKey += buff.getValue();
											}
											else {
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
								}
								else {
									this.outer.percentThornsListener = new CUnitDefaultThornsListener(true, totalNSThornsPctBuff);
									this.outer.addDamageTakenListener(this.outer.percentThornsListener);
								}
								break;

				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ALLATK")) || (((Enum<?>) _sw1).name().equals("ALLATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ATKSPD"))) || ((((Enum<?>) _sw1).name().equals("HPSTEAL"))) || ((((Enum<?>) _sw1).name().equals("THORNS"))) || ((((Enum<?>) _sw1).name().equals("THORNSPCT"))) || ((((Enum<?>) _sw1).name().equals("MAXHPPCT")) || (((Enum<?>) _sw1).name().equals("MAXHP")))) {

								float totalNSMaxHPBuff = 0;final CUnitComputeDerivedFieldsPart5 _s45e5 = new CUnitComputeDerivedFieldsPart5(this.outer, totalNSMaxHPBuff, buffKeyMap);
_s45e5.run();
buffKeyMap = _s45e5.buffKeyMap;
if (_s45e5.s45Broken) { break; }
if (_s45e5.s45Continued) { continue; }
if (_s45e5.s45Broken) { break; }
if (_s45e5.s45Continued) { continue; }


				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ALLATK")) || (((Enum<?>) _sw1).name().equals("ALLATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ATKSPD"))) || ((((Enum<?>) _sw1).name().equals("HPSTEAL"))) || ((((Enum<?>) _sw1).name().equals("THORNS"))) || ((((Enum<?>) _sw1).name().equals("THORNSPCT"))) || ((((Enum<?>) _sw1).name().equals("MAXHPPCT")) || (((Enum<?>) _sw1).name().equals("MAXHP"))) || ((((Enum<?>) _sw1).name().equals("MAXMPPCT")) || (((Enum<?>) _sw1).name().equals("MAXMP")))) {

								float totalNSMaxMPBuff = 0;final CUnitComputeDerivedFieldsPart7 _s45e6 = new CUnitComputeDerivedFieldsPart7(this.outer, totalNSMaxMPBuff, buffKeyMap);
_s45e6.run();
buffKeyMap = _s45e6.buffKeyMap;
if (_s45e6.s45Broken) { break; }
if (_s45e6.s45Continued) { continue; }
if (_s45e6.s45Continued) { continue; }


				}
				if (((((Enum<?>) _sw1).name().equals("DEF")) || (((Enum<?>) _sw1).name().equals("DEFPCT"))) || ((((Enum<?>) _sw1).name().equals("HPGEN")) || (((Enum<?>) _sw1).name().equals("HPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXHPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MPGEN")) || (((Enum<?>) _sw1).name().equals("MPGENPCT")) || (((Enum<?>) _sw1).name().equals("MAXMPGENPCT"))) || ((((Enum<?>) _sw1).name().equals("MVSPDPCT")) || (((Enum<?>) _sw1).name().equals("MVSPD"))) || ((((Enum<?>) _sw1).name().equals("MELEEATK")) || (((Enum<?>) _sw1).name().equals("MELEEATKPCT"))) || ((((Enum<?>) _sw1).name().equals("RNGDATK")) || (((Enum<?>) _sw1).name().equals("RNGDATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ALLATK")) || (((Enum<?>) _sw1).name().equals("ALLATKPCT"))) || ((((Enum<?>) _sw1).name().equals("ATKSPD"))) || ((((Enum<?>) _sw1).name().equals("HPSTEAL"))) || ((((Enum<?>) _sw1).name().equals("THORNS"))) || ((((Enum<?>) _sw1).name().equals("THORNSPCT"))) || ((((Enum<?>) _sw1).name().equals("MAXHPPCT")) || (((Enum<?>) _sw1).name().equals("MAXHP"))) || ((((Enum<?>) _sw1).name().equals("MAXMPPCT")) || (((Enum<?>) _sw1).name().equals("MAXMP"))) || !_swMatched1) {

								break;

				}
			} while (false);
		}

	}
}
