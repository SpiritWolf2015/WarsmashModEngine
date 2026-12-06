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

public class CUnit extends CWidget {
	private static final Logger LOGGER = LogManager.getLogger(CUnit.class);

	private static final int CHEESY_UNIQUE_NUMBER = 1337;

	private static RegionCheckerImpl regionCheckerImpl = new RegionCheckerImpl();

	 War3ID typeId;
	 float facing; // degrees
	 float mana;
	 int baseMaximumLife;
	 int maximumLife;
	 float lifeRegen;
	 float lifeRegenStrengthBonus;
	 float lifeRegenBonus;
	 float manaRegen;
	 float manaRegenIntelligenceBonus;
	 float manaRegenBonus;
	 int baseMaximumMana;
	 int maximumMana;
	 int speed;
	 int agilityDefensePermanentBonus;
	 float agilityDefenseTemporaryBonus;
	 int permanentDefenseBonus;
	 float temporaryDefenseBonus;
	 float totalTemporaryDefenseBonus;

	 int speedBonus;

	 CUnitDefaultThornsListener flatThornsListener = null;
	 CUnitDefaultThornsListener percentThornsListener = null;
	 CUnitDefaultLifestealListener lifestealListener = null;

	 final List<StateModBuff> stateModBuffs = new ArrayList<>();
	 final Map<NonStackingStatBuffType, Map<String, List<NonStackingStatBuff>>> nonStackingBuffs = new HashMap<>();
	 final Map<String, List<NonStackingFx>> nonStackingFx = new HashMap<>();
	 final Map<String, List<CBuff>> nonStackingDisplayBuffs = new HashMap<>();

	 int currentDefenseDisplay;
	 float currentDefense;
	 float baseLifeRegenPerTick;
	 float currentLifeRegenPerTick;
	 float currentManaRegenPerTick;
	 CDefenseType defenseType;

	private int cooldownEndTime = 0;
	 float flyHeight;
	 float turnRate;
	 float propWindow;
	 int playerIndex;

	 final List<CAbility> abilities = new ArrayList<>();
	 final List<CAbility> disabledAbilities = new ArrayList<>();
	 final List<Trigger> onTickTriggers = new ArrayList<>();

	 CBehavior currentBehavior;
	 final Queue<COrder> orderQueue = new LinkedList<>();
	 CUnitType unitType;

	 Rectangle collisionRectangle;
	 PathingGridRemovablePathingMapInstance pathingInstance;

	 final EnumSet<CUnitClassification> classifications = EnumSet.noneOf(CUnitClassification.class);
	 final EnumSet<CTargetType> targetedAs = EnumSet.noneOf(CTargetType.class);

	 int deathTurnTick;
	 boolean raisable;
	 boolean decays;
	 boolean corpse;
	 boolean boneCorpse;
	 boolean falseDeath;

	 transient CUnitAnimationListener unitAnimationListener;

	// if you use triggers for this then the transient tag here becomes really
	// questionable -- it already was -- but I meant for those to inform us
	// which fields shouldn't be persisted if we do game state save later
	 transient CUnitStateNotifier stateNotifier = new CUnitStateNotifier();
	 transient List<StateListenerUpdate> stateListenersUpdates = new ArrayList<>();
	 float acquisitionRange;
	private transient static AutoAttackTargetFinderEnum autoAttackTargetFinderEnum = new AutoAttackTargetFinderEnum();
	private transient static AutocastTargetFinderEnum autocastTargetFinderEnum = new AutocastTargetFinderEnum();
	 transient CAutocastAbility autocastAbility = null;

	 transient CBehaviorMove moveBehavior;
	private transient CBehaviorAttack attackBehavior;
	private transient CBehaviorAttackMove attackMoveBehavior;
	private transient CBehaviorFollow followBehavior;
	 transient CBehaviorPatrol patrolBehavior;
	 transient CBehaviorStop stopBehavior;
	 transient CBehaviorHoldPosition holdPositionBehavior;
	private transient CBehaviorBoardTransport boardTransportBehavior;
	 boolean constructing = false;
	 boolean constructingPaused = false;
	 boolean structure;
	 War3ID upgradeIdType = null;
	 float constructionProgress;
	 boolean hidden = false;
	 boolean paused = false;
	 boolean acceptingOrders = true;
	 boolean invulnerable = false;
	private boolean magicImmune = false;
	 boolean morphImmune = false;
	 boolean resistant = false;
	 boolean autoAttack = true;
	 boolean autoCast = true;
	 boolean assistAlly = true;
	 boolean moveDisabled = false;
	 boolean noUnitCollision = false;
	 boolean noBuildingCollision = false;
	 CBehavior defaultBehavior;
	 CBehavior interruptedDefaultBehavior;
	 CBehavior interruptedBehavior;
	 COrder lastStartedOrder = null;
	 CUnit worker;
	 boolean workerInside;
	private int powerWorkers;
	 final War3ID[] buildQueue = new War3ID[WarsmashConstants.BUILD_QUEUE_SIZE];
	 final QueueItemType[] buildQueueTypes = new QueueItemType[WarsmashConstants.BUILD_QUEUE_SIZE];
	 boolean queuedUnitFoodPaid = false;
	 AbilityTarget rallyPoint;

	 int foodMade;
	 int foodUsed;

	private int triggerEditorCustomValue;

	 List<CUnitAttack> unitSpecificAttacks;
	private List<CUnitAttack> unitSpecificCurrentAttacks;
	private boolean disableAttacks;
	  CUnitAttackVisionFogModifier attackFogMod;

	private final Map<CUnitAttackPreDamageListenerPriority, List<CUnitAttackPreDamageListener>> preDamageListeners = new HashMap<>();
	private final List<CUnitAttackPostDamageListener> postDamageListeners = new ArrayList<>();
	 final List<CUnitAttackDamageTakenModificationListener> damageTakenModificationListeners = new ArrayList<>();
	 final List<CUnitAttackFinalDamageTakenModificationListener> finalDamageTakenModificationListeners = new ArrayList<>();
	 final List<CUnitAttackDamageTakenListener> damageTakenListeners = new ArrayList<>();
	private final Map<CUnitDeathReplacementEffectPriority, List<CUnitDeathReplacementEffect>> deathReplacementEffects = new HashMap<>();
	private final List<CUnitAttackEvasionListener> evasionListeners = new ArrayList<>();
	private final List<CUnitAttackProjReactionListener> attackProjReactionListeners = new ArrayList<>();
	private final List<CUnitAbilityProjReactionListener> abilityProjReactionListeners = new ArrayList<>();
	private final List<CUnitAbilityEffectReactionListener> abilityEffectReactionListeners = new ArrayList<>();

	 final List<CUnitBehaviorChangeListener> behaviorChangeListeners = new ArrayList<>();

	 transient Set<CRegion> containingRegions = new LinkedHashSet<>();
	 transient Set<CRegion> priorContainingRegions = new LinkedHashSet<>();

	 boolean constructionConsumesWorker;
	 boolean explodesOnDeath;
	 War3ID explodesOnDeathBuffId;
	 final IntIntMap rawcodeToCooldownExpireTime = new IntIntMap();
	 final IntIntMap rawcodeToCooldownStartTime = new IntIntMap();

	 byte invisLevels = 0;
	 CTimer fadeTimer;
	 final List<Integer> detectorLevels = new ArrayList<>(1);
	 long detections = 0;

	private MovementType movementOverride = null;

	public CUnit(final int handleId, final int playerIndex, final float x, final float y, final float life,
			final War3ID typeId, final float facing, final float mana, final int maximumLife, final float lifeRegen,
			final int maximumMana, final int speed, final CUnitType unitType) {
		super(handleId, x, y, life);new CUnitCUnitPart1(this, speed, mana, lifeRegen, typeId, maximumMana, unitType, playerIndex, facing, maximumLife).run();
	}

	 void beginBehavior(final CSimulation game, final CBehavior behavior) {
		if (this.currentBehavior != behavior) {
			final int lastBehaviorHighlightOrderId = this.currentBehavior != null
					? this.currentBehavior.getHighlightOrderId()
					: -1;
			if (this.currentBehavior != null) {
				this.currentBehavior.end(game, false);
			}

			fireBehaviorChangeEvent(game, behavior, false);

			this.currentBehavior = behavior;

			if (this.currentBehavior != null) {
				this.currentBehavior.begin(game);

				if (this.currentBehavior.getHighlightOrderId() != lastBehaviorHighlightOrderId) {
					this.stateNotifier.ordersChanged();
				}
			}
		}
	}

	public CBehavior finishMoveBehavior(final CSimulation game, final CBehavior behavior) {
		fireBehaviorChangeEvent(game, behavior, false);

		return behavior.update(game);
	}

	public void fireBehaviorChangeEvent(final CSimulation game, final CBehavior behavior, final boolean ongoing) {
		for (final CUnitBehaviorChangeListener listener : new ArrayList<>(this.behaviorChangeListeners)) {
			listener.onChange(game, this, this.currentBehavior, behavior, ongoing);
		}
	}

	public void performDefaultBehavior(final CSimulation game) {
		beginBehavior(game, this.defaultBehavior);
	}

	public void regeneratePathingInstance(final CSimulation game, final BufferedImage buildingPathingPixelMap) {
		float unitX = getX();new CUnitRegeneratePathingInstancePart1(this, buildingPathingPixelMap, unitX, game).run();
	}

	public float getLifeRegenBonus() {
		return this.lifeRegenBonus;
	}

	public void setLifeRegenStrengthBonus(final float lifeRegenStrengthBonus) {
		this.lifeRegenStrengthBonus = lifeRegenStrengthBonus;new CUnitSetLifeRegenStrengthBonusPart1(this).run();
	}

	public void startInvisibilityTimer(final float durationSeconds, final StateModBuff stateModBuff) {
		this.fadeTimer = new CUnitCTimerUnitFade(this, stateModBuff);new CUnitStartInvisibilityTimerPart1(this).run();
	}

	public void setFadeTimer(final CTimer whichTimer) {
		this.fadeTimer = whichTimer;
	}

	public CTimer getFadeTimer() {
		return this.fadeTimer;
	}

	public byte getInvisLevels() {
		return this.invisLevels;
	}

	public void addNonStackingStatBuff(final NonStackingStatBuff buff) {
		if (buff.getBuffType() == NonStackingStatBuffType.ALLATK) {
			Map<String, List<NonStackingStatBuff>> buffKeyMap = this.nonStackingBuffs
					.get(NonStackingStatBuffType.MELEEATK);new CUnitAddNonStackingStatBuffPart1(this, buffKeyMap, buff).run();
		}
		else if (buff.getBuffType() == NonStackingStatBuffType.ALLATKPCT) {
			Map<String, List<NonStackingStatBuff>> buffKeyMap = this.nonStackingBuffs
					.get(NonStackingStatBuffType.MELEEATKPCT);new CUnitAddNonStackingStatBuffPart2(this, buff, buffKeyMap).run();
		}
		else {
			Map<String, List<NonStackingStatBuff>> buffKeyMap = this.nonStackingBuffs.get(buff.getBuffType());
			if (buffKeyMap == null) {
				buffKeyMap = new HashMap<>();
				this.nonStackingBuffs.put(buff.getBuffType(), buffKeyMap);
			}
			List<NonStackingStatBuff> theList = buffKeyMap.get(buff.getStackingKey());
			if (theList == null) {
				theList = new ArrayList<>();
				buffKeyMap.put(buff.getStackingKey(), theList);
			}
			theList.add(buff);
		}
		computeDerivedFields(buff.getBuffType());
	}

	public void removeNonStackingStatBuff(final NonStackingStatBuff buff) {
		if (buff.getBuffType() == NonStackingStatBuffType.ALLATK) {
			Map<String, List<NonStackingStatBuff>> buffKeyMap = this.nonStackingBuffs
					.get(NonStackingStatBuffType.MELEEATK);new CUnitRemoveNonStackingStatBuffPart1(this, buff, buffKeyMap, LOGGER).run();
			try {
				buffKeyMap.get(buff.getStackingKey()).remove(buff);
			}
			catch (final Exception e) {
				LOGGER.error(e.getLocalizedMessage());
				LOGGER.error(e.getStackTrace().toString());
				LOGGER.error("From: " + getTypeId().asStringValue());
			}
		}
		else if (buff.getBuffType() == NonStackingStatBuffType.ALLATKPCT) {
			Map<String, List<NonStackingStatBuff>> buffKeyMap = this.nonStackingBuffs
					.get(NonStackingStatBuffType.MELEEATKPCT);new CUnitRemoveNonStackingStatBuffPart2(this, LOGGER, buff, buffKeyMap).run();
			try {
				buffKeyMap.get(buff.getStackingKey()).remove(buff);
			}
			catch (final Exception e) {
				LOGGER.error(e.getLocalizedMessage());
				LOGGER.error(e.getStackTrace().toString());
				LOGGER.error("From: " + getTypeId().asStringValue());
			}
		}
		else {
			final Map<String, List<NonStackingStatBuff>> buffKeyMap = this.nonStackingBuffs.get(buff.getBuffType());
			try {
				buffKeyMap.get(buff.getStackingKey()).remove(buff);
			}
			catch (final Exception e) {
				LOGGER.error(e.getLocalizedMessage());
				LOGGER.error(e.getStackTrace().toString());
				LOGGER.error("From: " + getTypeId().asStringValue());
			}
		}
		computeDerivedFields(buff.getBuffType());
	}

	public void addStateModBuff(final StateModBuff listener) {
		if (!this.stateModBuffs.contains(listener)) {
			this.stateModBuffs.add(0, listener);
		}
	}

	public void removeStateModBuff(final StateModBuff listener) {
		this.stateModBuffs.remove(listener);
	}

	public void removeAllStateModBuffs(final StateModBuffType type) {
		for (int i = this.stateModBuffs.size() - 1; i >= 0; i--) {
			if (this.stateModBuffs.get(i).getBuffType() == type) {
				this.stateModBuffs.remove(i);
			}
		}
	}

	public void computeUnitState(final CSimulation game, final StateModBuffType type) {
new CUnitMethodsPart3(this).run(game, type);
}

	public void computeDerivedFields(final NonStackingStatBuffType type) {
new CUnitMethodsPart2(this).run(type);
}

	public NonStackingFx addNonStackingFx(final CSimulation game, final String stackingKey, final War3ID id,
			final CEffectType target) {
		List<NonStackingFx> existingArts = this.nonStackingFx.get(stackingKey);final CUnitAddNonStackingFxPart2 _s45h = new CUnitAddNonStackingFxPart2(this, target, existingArts, stackingKey, id, game);
_s45h.run();
NonStackingFx newFx = _s45h.newFx;
		return newFx;
	}

	public void removeNonStackingFx(final CSimulation game, final NonStackingFx fx) {
		final List<NonStackingFx> existingArts = this.nonStackingFx.get(fx.getStackingKey());
		if (existingArts != null) {
			existingArts.remove(fx);
			if (existingArts.isEmpty()) {
				fx.getArt().remove();
			}
		}
	}

	public void addNonStackingDisplayBuff(final CSimulation game, final String stackingKey, final CBuff buff) {
		List<CBuff> existingBuffs = this.nonStackingDisplayBuffs.get(stackingKey);final CUnitAddNonStackingDisplayBuffPart1 _s45h = new CUnitAddNonStackingDisplayBuffPart1(this, buff, game, stackingKey, existingBuffs);
_s45h.run();
CBuff currentBuff = _s45h.currentBuff;
	}

	public void removeNonStackingDisplayBuff(final CSimulation game, final String stackingKey, final CBuff buff) {
		final List<CBuff> existingBuffs = this.nonStackingDisplayBuffs.get(stackingKey);
		if (existingBuffs != null) {
			existingBuffs.remove(buff);final CUnitRemoveNonStackingDisplayBuffPart2 _s45h = new CUnitRemoveNonStackingDisplayBuffPart2(this, buff);
_s45h.run();
CBuff currentBuff = _s45h.currentBuff;

			if (currentBuff == buff) {
				this.remove(game, currentBuff);
				if (!existingBuffs.isEmpty()) {
					currentBuff = null;new CUnitRemoveNonStackingDisplayBuffPart1(this, currentBuff, existingBuffs, game).run();
				}
			}
		}
	}

	 void initializeNonStackingBuffs() {
		this.nonStackingBuffs.put(NonStackingStatBuffType.ATKSPD, new HashMap<>(1));new CUnitInitializeNonStackingBuffsPart1(this).run();
	}

	 void initializeListenerLists() {
		for (final CUnitAttackPreDamageListenerPriority priority : CUnitAttackPreDamageListenerPriority.values()) {
			this.preDamageListeners.put(priority, new ArrayList<>());
		}
		for (final CUnitDeathReplacementEffectPriority priority : CUnitDeathReplacementEffectPriority.values()) {
			this.deathReplacementEffects.put(priority, new ArrayList<>());
		}
	}

	 void computeAllDerivedFields() {
		this.baseLifeRegenPerTick = this.lifeRegen * WarsmashConstants.SIMULATION_STEP_TIME;new CUnitComputeAllDerivedFieldsPart1(this).run();
	}

	 void computeAllUnitStates(final CSimulation game) {
		computeUnitState(game, StateModBuffType.DETECTOR);new CUnitComputeAllUnitStatesPart1(this, game).run();
	}

	public void setManaRegenIntelligenceBonus(final float manaRegenIntelligenceBonus) {
		this.manaRegenIntelligenceBonus = manaRegenIntelligenceBonus;new CUnitSetManaRegenIntelligenceBonusPart1(this).run();
	}

	public void setLifeRegenBonus(final float lifeRegenBonus) {
		this.lifeRegenBonus = lifeRegenBonus;new CUnitSetLifeRegenBonusPart1(this).run();
	}

	public void setManaRegenBonus(final float manaRegenBonus) {
		this.manaRegenBonus = manaRegenBonus;new CUnitSetManaRegenBonusPart1(this).run();
	}

	public void setManaRegen(final float manaRegen) {
		this.manaRegen = manaRegen;new CUnitSetManaRegenPart1(this).run();
	}

	public float getManaRegenBonus() {
		return this.manaRegenBonus;
	}

	public float getManaRegen() {
		return this.manaRegen;
	}

	public void setAgilityDefensePermanentBonus(final int agilityDefensePermanentBonus) {
		this.agilityDefensePermanentBonus = agilityDefensePermanentBonus;new CUnitSetAgilityDefensePermanentBonusPart1(this).run();
	}

	public void setAgilityDefenseTemporaryBonus(final float agilityDefenseTemporaryBonus) {
		this.agilityDefenseTemporaryBonus = agilityDefenseTemporaryBonus;new CUnitSetAgilityDefenseTemporaryBonusPart1(this).run();
	}

	public void setPermanentDefenseBonus(final int permanentDefenseBonus) {
		this.permanentDefenseBonus = permanentDefenseBonus;new CUnitSetPermanentDefenseBonusPart1(this).run();
	}

	public int getPermanentDefenseBonus() {
		return this.permanentDefenseBonus;
	}

	public void setTemporaryDefenseBonus(final float temporaryDefenseBonus) {
		this.temporaryDefenseBonus = temporaryDefenseBonus;new CUnitSetTemporaryDefenseBonusPart1(this).run();
	}

	public float getTemporaryDefenseBonus() {
		return this.temporaryDefenseBonus;
	}

	public float getTotalTemporaryDefenseBonus() {
		return this.totalTemporaryDefenseBonus;
	}

	public int getCurrentDefenseDisplay() {
		return this.currentDefenseDisplay;
	}

	public void setUnitAnimationListener(final CUnitAnimationListener unitAnimationListener) {
		this.unitAnimationListener = unitAnimationListener;new CUnitSetUnitAnimationListenerPart1(this).run();
	}

	public CUnitAnimationListener getUnitAnimationListener() {
		return this.unitAnimationListener;
	}

	public void registerOnTickEvent(final Trigger trigger) {
		this.onTickTriggers.add(trigger);new CUnitRegisterOnTickEventPart1(this).run();
	}

	public void unregisterOnTickEvent(final Trigger trigger) {
		this.onTickTriggers.remove(trigger);new CUnitUnregisterOnTickEventPart1(this).run();
	}

	public void add(final CSimulation simulation, final CAbility ability) {
		this.abilities.add(ability);new CUnitAddPart2(this, simulation, ability).run();
	}

	public void add(final CSimulation simulation, final CBuff ability) {
		if (this.abilities.contains(ability) && (ability instanceof ABGenericTimedBuff)) {
			((ABGenericTimedBuff) ability).updateExpiration(simulation, this);
		}
		else {
			this.abilities.add(ability);new CUnitAddPart1(this, simulation, ability).run();
		}
	}

	public void remove(final CSimulation simulation, final CAbility ability) {
		if (this.disabledAbilities.contains(ability)) {
			this.abilities.remove(ability);new CUnitRemovePart2(this, ability, simulation).run();
		}
		else {
			this.abilities.remove(ability);new CUnitRemovePart3(this, ability, simulation).run();
		}
	}

	public void remove(final CSimulation simulation, final CBuff ability) {
		this.abilities.remove(ability);new CUnitRemovePart1(this, ability).run();
	}

	public void checkDisabledAbilities(final CSimulation simulation, final boolean disable) {
		if (disable) {
			for (final CAbility ability : this.abilities) {
				if (!ability.isRequirementsMet(simulation, this)) {
					ability.setDisabled(true, CAbilityDisableType.REQUIREMENTS);
				}
				if (simulation.getPlayer(this.playerIndex).isAbilityDisabled(ability.getAlias())) {
					ability.setDisabled(true, CAbilityDisableType.PLAYER);
				}
				if (ability.isDisabled() && !this.disabledAbilities.contains(ability)) {
//					System.err.println("Disabling ability: " + ability.getAlias().asStringValue());
					this.disabledAbilities.add(ability);new CUnitCheckDisabledAbilitiesPart1(this, ability, simulation).run();
					if ((this.currentBehavior != null)
							&& ability.equals(this.currentBehavior.visit(BehaviorAbilityVisitor.INSTANCE))) {
						performDefaultBehavior(simulation);
					}
				}
			}
		}
		else {
			for (final CAbility ability : new ArrayList<>(this.disabledAbilities)) {
				if (ability.isRequirementsMet(simulation, this)) {
					ability.setDisabled(false, CAbilityDisableType.REQUIREMENTS);
				}
				if (!simulation.getPlayer(this.playerIndex).isAbilityDisabled(ability.getAlias())) {
					ability.setDisabled(false, CAbilityDisableType.PLAYER);
				}
				if (!ability.isDisabled()) {
					ability.onAdd(simulation, this);new CUnitCheckDisabledAbilitiesPart2(this, ability).run();
				}
			}
		}
		fireCooldownsChangedEvent();
	}

	public War3ID getTypeId() {
		return this.typeId;
	}

	/**
	 * @return facing in DEGREES
	 */
	public float getFacing() {
		return this.facing;
	}

	public float getMana() {
		return this.mana;
	}

	public int getMaximumMana() {
		return this.maximumMana;
	}

	public int getMaximumLife() {
		return this.maximumLife;
	}

	public void setTypeId(final CSimulation game, final War3ID typeId) {
		setTypeId(game, typeId, true);
	}

	public void setTypeId(final CSimulation game, final War3ID typeId, final boolean updateArt) {
		game.getWorldCollision().removeUnit(this);new CUnitSetTypeIdPart1(this, game, typeId, updateArt).run();
	}

	public void setFacing(final float facing) {
		// java modulo output can be negative, but not if we
		// force positive and modulo again
		this.facing = ((facing % 360) + 360) % 360;
	}

	public void setMana(final float mana) {
		this.mana = mana;new CUnitSetManaPart1(this).run();
	}

	public void setMaximumLife(final int maximumLife) {
		this.baseMaximumLife = maximumLife;new CUnitSetMaximumLifePart1(this).run();
	}

	public void addMaxLifeRelative(final CSimulation game, final int hitPointBonus) {
		final int oldMaximumLife = getMaximumLife();new CUnitAddMaxLifeRelativePart1(this, oldMaximumLife, hitPointBonus, game).run();
	}

	public void setMaximumMana(final int maximumMana) {
		this.baseMaximumMana = maximumMana;new CUnitSetMaximumManaPart1(this).run();
	}

	public void setSpeed(final int speed) {
		this.speed = speed;new CUnitSetSpeedPart1(this).run();
	}

	public int getSpeed() {
		return this.speed + this.speedBonus;
	}

	/**
	 * Updates one tick of simulation logic and return true if it's time to remove
	 * this unit from the game.
	 */
public boolean update(final CSimulation game) {
return new CUnitMethodsPart1(this, LOGGER).run(game);
}

	 void popoutWorker(final CSimulation game) {
		if ((this.worker != null) && this.workerInside) {
			this.worker.setInvulnerable(false);
			this.worker.setHidden(false);
			this.worker.setPaused(false);
			this.worker.nudgeAround(game, this);
			if (this.constructionConsumesWorker) {
				game.getPlayer(this.worker.getPlayerIndex()).setUnitFoodUsed(this.worker,
						this.worker.getUnitType().getFoodUsed());
			}
		}
		this.worker = null;
	}

	public boolean autoAcquireTargets(final CSimulation game, final boolean disableMove) {
		final boolean autocast = this.autoCast ? autoAcquireAutocastTargets(game, disableMove) : false;
		if (!autocast) {
			if (this.autoAttack) {
				return autoAcquireAttackTargets(game, disableMove);
			}
		}
		return autocast;
	}

	public boolean autoAcquireAutocastTargets(final CSimulation game, final boolean disableMove) {
		if ((this.autocastAbility != null) && !this.autocastAbility.isDisabled()) {
			if (this.autocastAbility.getAutocastType() == AutocastType.NOTARGET) {
				final BooleanAbilityTargetCheckReceiver<Void> booleanTargetReceiver = BooleanAbilityTargetCheckReceiver
						.<Void>getInstance().reset();new CUnitAutoAcquireAutocastTargetsPart2(this, booleanTargetReceiver, game).run();
				if (booleanTargetReceiver.isTargetable()) {
					return this.order(game, this.autocastAbility.getBaseOrderId(), null);
				}
			}
			else if (this.autocastAbility.getAutocastType() != AutocastType.NONE) {
				if (this.collisionRectangle != null) {
					tempRect.set(this.collisionRectangle);
				}
				else {
					tempRect.set(getX(), getY(), 0, 0);
				}
				final float halfSize = this.acquisitionRange;new CUnitAutoAcquireAutocastTargetsPart1(this, halfSize, autocastTargetFinderEnum, game, disableMove).run();
				if (autocastTargetFinderEnum.currentUnitTarget != null) {
					this.order(game, this.autocastAbility.getBaseOrderId(), autocastTargetFinderEnum.currentUnitTarget);
					return true;
				}
			}
		}
		return false;
	}

	public boolean autoAcquireAttackTargets(final CSimulation game, final boolean disableMove) {
		if (!getCurrentAttacks().isEmpty() && !this.classifications.contains(CUnitClassification.PEON)) {
			if (this.collisionRectangle != null) {
				tempRect.set(this.collisionRectangle);
			}
			else {
				tempRect.set(getX(), getY(), 0, 0);
			}
			final float halfSize = this.acquisitionRange;new CUnitAutoAcquireAttackTargetsPart1(this, halfSize, autoAttackTargetFinderEnum, game, disableMove).run();
			return autoAttackTargetFinderEnum.foundAnyTarget;
		}
		return false;
	}

	public float getEndingDecayTime(final CSimulation game) {
		if (isBuilding()) {
			return game.getGameplayConstants().getStructureDecayTime();
		}
		if (this.unitType.isHero()) {
			return game.getGameplayConstants().getDissipateTime();
		}
		return game.getGameplayConstants().getBoneDecayTime();
	}

	public void order(final CSimulation game, final COrder order, final boolean queue) {
new CUnitMethodsPart11(this).run(game, order, queue);
}

	public boolean order(final CSimulation simulation, final int orderId, final AbilityTarget target) {
		if (orderId == OrderIds.stop) {
			order(simulation, new COrderNoTarget(0, orderId, false), false);
			return true;
		}
		for (final CAbility ability : this.abilities) {
			final BooleanAbilityActivationReceiver activationReceiver = BooleanAbilityActivationReceiver.INSTANCE;new CUnitOrderPart1(this, simulation, orderId, activationReceiver, ability).run();
			if (activationReceiver.isOk()) {
				if (target == null) {
					final BooleanAbilityTargetCheckReceiver<Void> booleanTargetReceiver = BooleanAbilityTargetCheckReceiver
							.<Void>getInstance().reset();new CUnitOrderPart3(this, orderId, booleanTargetReceiver, simulation, ability).run();
					if (booleanTargetReceiver.isTargetable()) {
						order(simulation, new COrderNoTarget(ability.getHandleId(), orderId, false), false);
						return true;
					}
				}
				else {
					final boolean targetable = target.visit(new CUnitOrderTargetVisitor(this, ability, simulation, orderId));
					if (targetable) {
						return true;
					}
				}
			}
		}
		return false;
	}

	 CBehavior beginOrder(final CSimulation game, final COrder order) {
		this.lastStartedOrder = order;final CUnitBeginOrderPart2 _s45h6 = new CUnitBeginOrderPart2(this);
_s45h6.run();
CBehavior nextBehavior = _s45h6.nextBehavior;
		if (order != null) {
			nextBehavior = order.begin(game, this);
		}
		else {
			nextBehavior = this.defaultBehavior;
		}
		return nextBehavior;
	}

	public CBehavior getCurrentBehavior() {
		return this.currentBehavior;
	}

	public List<CAbility> getAbilities() {
		return this.abilities;
	}

	public <T> T getAbility(final CAbilityVisitor<T> visitor) {
		for (final CAbility ability : this.abilities) {
			final T visited = ability.visit(visitor);
			if (visited != null) {
				return visited;
			}
		}
		return null;
	}

	public <T extends CAbility> T getFirstAbilityOfType(final Class<T> cAbilityClass) {
		for (final CAbility ability : this.abilities) {
			if (cAbilityClass.isAssignableFrom(ability.getClass())) {
				return (T) ability;
			}
		}
		return null;
	}

	public void setCooldownEndTime(final int cooldownEndTime) {
		this.cooldownEndTime = cooldownEndTime;
	}

	public int getCooldownEndTime() {
		return this.cooldownEndTime;
	}

	@Override
	public float getFlyHeight() {
		return this.flyHeight;
	}

	public void setFlyHeight(final float flyHeight) {
		this.flyHeight = flyHeight;
	}

	public float getTurnRate() {
		return this.turnRate;
	}

	public void setTurnRate(final float turnRate) {
		this.turnRate = turnRate;
	}

	public float getPropWindow() {
		return this.propWindow;
	}

	public void setPropWindow(final float propWindow) {
		this.propWindow = propWindow;
	}

	public int getPlayerIndex() {
		return this.playerIndex;
	}

	public void setPlayerIndex(final CSimulation simulation, final int playerIndex, final boolean changeColor) {
		this.playerIndex = playerIndex;
		if (changeColor) {
			simulation.changeUnitColor(this, playerIndex);
		}
	}

	public CUnitType getUnitType() {
		return this.unitType;
	}

	public void setCollisionRectangle(final Rectangle collisionRectangle) {
		this.collisionRectangle = collisionRectangle;
	}

	public Rectangle getCollisionRectangle() {
		return this.collisionRectangle;
	}

	public void setX(final float newX, final CWorldCollision collision, final CRegionManager regionManager) {
		final float prevX = getX();new CUnitSetXPart1(this, newX, regionManager, collision, prevX).run();
	}

	public void setY(final float newY, final CWorldCollision collision, final CRegionManager regionManager) {
		final float prevY = getY();new CUnitSetYPart1(this, newY, collision, prevY).run();
	}

	public void setPointAndCheckUnstuck(final float newX, final float newY, final CSimulation game) {
		final CWorldCollision collision = game.getWorldCollision();final CUnitSetPointAndCheckUnstuckPart3 _s45h = new CUnitSetPointAndCheckUnstuckPart3(this, newX, newY, game);
_s45h.run();
CUnitSetPointAndCheckUnstuckPart2 _s45h7 = _s45h._s45h7;float outputY = _s45h.outputY;PathingGrid pathingGrid = _s45h.pathingGrid;float collisionSize = _s45h7.collisionSize;int checkY = _s45h7.checkY;int checkX = _s45h7.checkX;float outputX = _s45h7.outputX;
		if (isBuilding() && (this.unitType.getBuildingPathingPixelMap() != null)) {
			tempRect.setSize(this.unitType.getBuildingPathingPixelMap().getWidth() * 32,
					this.unitType.getBuildingPathingPixelMap().getHeight() * 32);
			collisionSize = tempRect.getWidth() / 2;
		}
		else if (this.collisionRectangle != null) {
			tempRect.set(this.collisionRectangle);
			collisionSize = this.unitType.getCollisionSize();
		}
		else {
			tempRect.setSize(16, 16);
			collisionSize = this.unitType.getCollisionSize();
		}
		for (int i = 0; i < 300; i++) {
			final float centerX = newX + (checkX * 64);
			final float centerY = newY + (checkY * 64);
			tempRect.setCenter(centerX, centerY);
			if (!collision.intersectsAnythingOtherThan(tempRect, this, getMovementType(), false)
					&& pathingGrid.isPathable(centerX, centerY, getMovementType(), collisionSize)) {
				outputX = centerX;
				outputY = centerY;
				break;
			}
			final double angle = (((int) Math.floor(Math.sqrt((4 * i) + 1)) % 4) * Math.PI) / 2;
			checkX -= (int) Math.cos(angle);
			checkY -= (int) Math.sin(angle);
		}
		setPoint(outputX, outputY, collision, game.getRegionManager());
		game.unitRepositioned(this);
	}

	public void setPoint(final float newX, final float newY, final CWorldCollision collision,
			final CRegionManager regionManager) {
		final float prevX = getX();new CUnitSetPointPart1(this, collision, prevX, newX, regionManager, newY).run();
	}

	 void checkRegionEvents(final CRegionManager regionManager) {
		final Set<CRegion> temp = this.containingRegions;new CUnitCheckRegionEventsPart1(this, regionCheckerImpl, regionManager, temp).run();
		for (final CRegion region : this.priorContainingRegions) {
			if (!this.containingRegions.contains(region)) {
				regionManager.onUnitLeaveRegion(this, region);
			}
		}
	}

	public EnumSet<CUnitClassification> getClassifications() {
		return this.classifications;
	}

	public boolean addClassification(final CUnitClassification unitClassification) {
		return this.classifications.add(unitClassification);
	}

	public boolean removeClassification(final CUnitClassification unitClassification) {
		return this.classifications.remove(unitClassification);
	}

	public float getDefense() {
		return this.currentDefense;
	}

	@Override
	public float getImpactZ() {
		return this.unitType.getImpactZ();
	}

	public double angleTo(final AbilityTarget target) {
		final double dx = target.getX() - getX();final CUnitAngleToPart2 _s45h = new CUnitAngleToPart2(this, target);
_s45h.run();
double dy = _s45h.dy;

		return StrictMath.atan2(dy, dx);
	}

	public double distance(final AbilityTarget target) {
		double dx = StrictMath.abs(target.getX() - getX());final CUnitDistancePart5 _s45h = new CUnitDistancePart5(this, target, dx);
_s45h.run();
double dy = _s45h.dy;CUnitDistancePart2 _s45h9 = _s45h._s45h9;double groundDistance = _s45h9.groundDistance;
		if (groundDistance < 0) {
			groundDistance = 0;
		}
		return groundDistance;
	}

	@Override
	public double distance(final float x, final float y) {
		return distance((double) x, (double) y);
	}

	public double distance(final double x, final double y) {
		double dx = Math.abs(x - getX());final CUnitDistancePart4 _s45h = new CUnitDistancePart4(this, y, dx);
_s45h.run();
CUnitDistancePart3 _s45h10 = _s45h._s45h10;double groundDistance = _s45h.groundDistance;double dy = _s45h10.dy;
		if (groundDistance < 0) {
			groundDistance = 0;
		}
		return groundDistance;
	}

	public boolean checkForMiss(final CSimulation simulation, final CUnit source, final boolean isAttack,
			final boolean isRanged, final CAttackType attackType, final CDamageType damageType, final float damage,
			final float bonusDamage) {
		boolean miss = false;
		if (isAttack) {
			for (final CUnitAttackEvasionListener listener : new ArrayList<>(this.evasionListeners)) {
				miss = miss || listener.onAttack(simulation, source, this, isAttack, isRanged, damageType);
			}
		}
		return miss;
	}

	public boolean checkForAttackProjReaction(final CSimulation simulation, final CUnit source,
			final CAttackProjectile projectile) {
		boolean allow = true;
		for (final CUnitAttackProjReactionListener listener : new ArrayList<>(this.attackProjReactionListeners)) {
			if (allow) {
				allow = allow && listener.onHit(simulation, source, this, projectile);
			}
		}
		return allow;
	}

	public boolean checkForAbilityProjReaction(final CSimulation simulation, final CUnit source,
			final CProjectile projectile) {
		boolean allow = true;
		for (final CUnitAbilityProjReactionListener listener : new ArrayList<>(this.abilityProjReactionListeners)) {
			if (allow) {
				allow = allow && listener.onHit(simulation, source, this, projectile);
			}
		}
		return allow;
	}

	public boolean checkForAbilityEffectReaction(final CSimulation simulation, final CUnit source,
			final CAbility ability) {
		boolean allow = true;
		for (final CUnitAbilityEffectReactionListener listener : new ArrayList<>(this.abilityEffectReactionListeners)) {
			if (allow) {
				allow = allow && listener.onHit(simulation, source, this, ability);
			}
		}
		return allow;
	}

	@Override
	public float damage(final CSimulation simulation, final CUnit source, final boolean isAttack,
			final boolean isRanged, final CAttackType attackType, final CDamageType damageType,
			final String weaponSoundType, final float damage) {
		return this.damage(simulation, source, isAttack, isRanged, attackType, damageType, weaponSoundType, damage, 0);
	}

	@Override
	public float damage(final CSimulation simulation, final CUnit source, final boolean isAttack,
			final boolean isRanged, final CAttackType attackType, final CDamageType damageType,
			final String weaponSoundType, final float damage, final float bonusDamage) {
		final boolean wasDead = isDead();
		if (wasDead) {
			return 0;
		}
		float trueDamage = 0;new CUnitDamagePart1(this, damage, source, bonusDamage, simulation).run();
		if (!this.invulnerable && isDead()) {
			if (!wasDead) {
				kill(simulation, source);
			}
		}
		else {
			if ((this.currentBehavior == null)
					|| ((this.currentBehavior == this.defaultBehavior) && this.currentBehavior.interruptable())) {
				boolean foundMatchingReturnFireAttack = false;
				if (!simulation.getPlayer(getPlayerIndex()).hasAlliance(source.getPlayerIndex(), CAllianceType.PASSIVE)
						&& !this.classifications.contains(CUnitClassification.PEON)) {
					for (final CUnitAttack attack : getCurrentAttacks()) {
						if (source.canBeTargetedBy(simulation, this, attack.getTargetsAllowed())) {
							final CBehaviorAttack attackBehaviorForAtk = getAttackBehavior();
							if (attackBehaviorForAtk != null) {
								beginBehavior(simulation, attackBehaviorForAtk.reset(simulation, OrderIds.attack,
										attack, source, false, CBehaviorAttackListener.DO_NOTHING));new CUnitDamagePart3(this, foundMatchingReturnFireAttack).run();
								break;
							}
						}
					}
				}
				if (!foundMatchingReturnFireAttack && this.unitType.isCanFlee() && !isMovementDisabled()
						&& (this.moveBehavior != null) && (this.playerIndex != source.getPlayerIndex())) {
					final double angleTo = source.angleTo(this);new CUnitDamagePart2(this, angleTo, simulation).run();
				}
			}
		}
		return trueDamage;
	}

	 void kill(final CSimulation simulation, final CUnit source) {
		beginBehavior(simulation, null);

		final CUnitDeathReplacementResult result = new CUnitDeathReplacementResult();
		CUnitDeathReplacementStacking allowContinue = new CUnitDeathReplacementStacking();
		for (final CUnitDeathReplacementEffectPriority priority : CUnitDeathReplacementEffectPriority.values()) {
			if (allowContinue.isAllowStacking()) {
				for (final CUnitDeathReplacementEffect effect : new ArrayList<>(
						this.deathReplacementEffects.get(priority))) {
					if (allowContinue.isAllowSamePriorityStacking()) {
						allowContinue = effect.onDeath(simulation, this, source, result);
					}
				}
			}
		}
		if (result.isReviving()) {
			return;
		}

		this.orderQueue.clear();new CUnitKillPart2(this, simulation).run();
		if (source != null) {
			simulation.getPlayer(source.getPlayerIndex()).addFogModifer(simulation,
					new CUnitDeathVisionFogModifier(this), false);
		}
		if (this.attackFogMod.getPlayerIndex() != this.playerIndex) {
			simulation.getPlayer(this.attackFogMod.getPlayerIndex()).removeFogModifer(simulation, this.attackFogMod);
			this.attackFogMod.setPlayerIndex(this.playerIndex);
		}

		if (result.isReincarnating()) {
			return;
		}

		if (this.constructing) {
			simulation.createDeathExplodeEffect(this, this.explodesOnDeathBuffId);
		}
		else {
			this.deathTurnTick = simulation.getGameTurnTick();
		}

		final CPlayer player = simulation.getPlayer(this.playerIndex);final CUnitKillPart1 _s45h11 = new CUnitKillPart1(this, player, source, simulation);
_s45h11.run();
CPlayer sourcePlayer = _s45h11.sourcePlayer;
		if (isExplodesOnDeath()) {
			setHidden(true);
			simulation.createDeathExplodeEffect(this, this.explodesOnDeathBuffId);
			simulation.removeUnit(this);
		}
	}

	public void killPathingInstance() {
		if (this.pathingInstance != null) {
			this.pathingInstance.remove();new CUnitKillPathingInstancePart1(this).run();
		}
	}

	public void kill(final CSimulation simulation) {
		if (!isDead()) {
			setLife(simulation, 0f);
		}
	}

	public boolean canReach(final AbilityTarget target, final float range) {
		final double distance = distance(target);
		if (target instanceof CUnit) {
			final CUnit targetUnit = (CUnit) target;
			final CUnitType targetUnitType = targetUnit.getUnitType();
			if (targetUnit.isBuilding() && (targetUnitType.getBuildingPathingPixelMap() != null)) {
				final BufferedImage buildingPathingPixelMap = targetUnitType.getBuildingPathingPixelMap();final CUnitCanReachPart3 _s45h = new CUnitCanReachPart3(this, target);
_s45h.run();
CUnitCanReachPart2 _s45h12 = _s45h._s45h12;float targetY = _s45h.targetY;float targetX = _s45h12.targetX;
				if (canReachToPathing(range, targetUnit.getFacing(), buildingPathingPixelMap, targetX, targetY)) {
					return true;
				}
			}
		}
		else if (target instanceof CDestructable) {
			final CDestructable targetDest = (CDestructable) target;final CUnitCanReachPart1 _s45h13 = new CUnitCanReachPart1(this, targetDest, target);
_s45h13.run();
float targetY = _s45h13.targetY;float targetX = _s45h13.targetX;BufferedImage pathingPixelMap = _s45h13.pathingPixelMap;
			if ((pathingPixelMap != null) && canReachToPathing(range, 270, pathingPixelMap, targetX, targetY)) {
				return true;
			}
		}
		return distance <= range;
	}

	public boolean canReach(final float x, final float y, final float range) {
		return distance(x, y) <= range; // TODO use dist squared for performance
	}

	public boolean canReachToPathing(final float range, final float rotationForPathing,
			final BufferedImage buildingPathingPixelMap, final float targetX, final float targetY) {
		if (buildingPathingPixelMap == null) {
			return canReach(targetX, targetY, range);
		}
		final int rotation = ((int) rotationForPathing + 450) % 360;final CUnitCanReachToPathingPart3 _s45h = new CUnitCanReachToPathingPart3(this, targetX, buildingPathingPixelMap, range, rotation, targetY);
_s45h.run();
int maxCheckX = _s45h.maxCheckX;CUnitCanReachToPathingPart2 _s45h14 = _s45h._s45h14;int gridWidth = _s45h14.gridWidth;int relativeGridX = _s45h14.relativeGridX;int minCheckY = _s45h14.minCheckY;int minCheckX = _s45h14.minCheckX;int rangeInCellsSquare = _s45h14.rangeInCellsSquare;int gridHeight = _s45h14.gridHeight;int relativeGridY = _s45h14.relativeGridY;int maxCheckY = _s45h14.maxCheckY;
		if ((minCheckX < gridWidth) && (maxCheckX >= 0)) {
			if ((minCheckY < gridHeight) && (maxCheckY >= 0)) {
				if (minCheckX < 0) {
					minCheckX = 0;
				}
				if (minCheckY < 0) {
					minCheckY = 0;
				}
				if (maxCheckX > (gridWidth - 1)) {
					maxCheckX = gridWidth - 1;
				}
				if (maxCheckY > (gridHeight - 1)) {
					maxCheckY = gridHeight - 1;
				}
				for (int checkX = minCheckX; checkX <= maxCheckX; checkX++) {
					for (int checkY = minCheckY; checkY <= maxCheckY; checkY++) {
						final int dx = relativeGridX - checkX;
						final int dy = relativeGridY - checkY;
						if (((dx * dx) + (dy * dy)) <= rangeInCellsSquare) {
							if (((getRGBFromPixelData(buildingPathingPixelMap, checkX, checkY, rotation)
									& 0xFF0000) >>> 16) > 127) {
								return true;
							}
						}
					}
				}
			}
		}
		return false;
	}

	private int getRGBFromPixelData(final BufferedImage buildingPathingPixelMap, final int checkX, final int checkY,
			final int rotation) {

		// Below: y is downwards (:()
		int x;int y;
				{
			final Object _sw71 = rotation;
				if ((((Number) _sw71).intValue() == 90)) {

								x = checkY;y = buildingPathingPixelMap.getWidth() - 1 - checkX;


				}
				else if ((((Number) _sw71).intValue() == 180)) {

								x = buildingPathingPixelMap.getWidth() - 1 - checkX;y = buildingPathingPixelMap.getHeight() - 1 - checkY;


				}
				else if ((((Number) _sw71).intValue() == 270)) {

								x = buildingPathingPixelMap.getHeight() - 1 - checkY;final CUnitGetRGBFromPixelDataPart1 _s45g1 = new CUnitGetRGBFromPixelDataPart1(this, checkX);
_s45g1.run();
y = _s45g1.y;


				}
				else if ((((Number) _sw71).intValue() == 0)) {

								x = checkX;
								y = checkY;

				}
				else {

								x = checkX;
								y = checkY;

				}
		}
		return buildingPathingPixelMap.getRGB(x, buildingPathingPixelMap.getHeight() - 1 - y);
	}

	public void addStateListener(final CUnitStateListener listener) {
		this.stateListenersUpdates.add(new StateListenerUpdate(listener, StateListenerUpdateType.ADD));
	}

	public void removeStateListener(final CUnitStateListener listener) {
		this.stateListenersUpdates.add(new StateListenerUpdate(listener, StateListenerUpdateType.REMOVE));
	}

	public boolean isCorpse() {
		return this.corpse;
	}

	public boolean isBoneCorpse() {
		return this.boneCorpse;
	}

	@Override
	public boolean canBeTargetedBy(final CSimulation simulation, final CUnit source,
			final EnumSet<CTargetType> targetsAllowed, final AbilityTargetCheckReceiver<CWidget> receiver) {
		return this.canBeTargetedBy(simulation, source, true, targetsAllowed, receiver);
	}

	public boolean canBeTargetedBy(final CSimulation simulation, final CUnit source, final boolean targeted,
			final EnumSet<CTargetType> targetsAllowed, final AbilityTargetCheckReceiver<CWidget> receiver) {
return new CUnitMethodsPart4(this).run(simulation, source, targeted, targetsAllowed, receiver);
}

	public boolean isMovementDisabled() {
		return (this.moveBehavior == null) || this.moveDisabled;
		// TODO this used to directly return the state of whether our unit was a
		// building. Will it be a problem that I changed it?
		// I was trying to fix attack move on stationary units which was crashing
	}

	public boolean isMovementOnWaterAllowed() {
		return !isMovementDisabled() && getMovementType().isPathable((short) ~PathingFlags.UNSWIMABLE);
	}

	public MovementType getMovementType() {
		if (isMovementDisabled()) {
			return MovementType.DISABLED;
		}
		return this.movementOverride != null ? this.movementOverride : getUnitType().getMovementType(); // later maybe
																										// it has unit
																										// instance
																										// override for
																										// windwalk, so
																										// this
		// wrapper exists to later mod
	}

	public void setNoCollisionMovementType(final boolean active) {
		if (active) {
			this.movementOverride = MovementType.FOOT_NO_COLLISION;
		}
		else {
			this.movementOverride = null;
		}
	}

	public float getAcquisitionRange() {
		return this.acquisitionRange;
	}

	public void setAcquisitionRange(final float acquisitionRange) {
		this.acquisitionRange = acquisitionRange;
	}

	public void setCurrentHp(final CSimulation game, final float hpValue) {
		setLife(game, Math.min(hpValue, getMaximumLife()));
	}

	public void heal(final CSimulation game, final float lifeToRegain) {
		setLife(game, Math.min(getLife() + lifeToRegain, getMaximumLife()));
	}

	public void restoreMana(final CSimulation game, final float manaToRegain) {
		setMana(Math.min(getMana() + manaToRegain, getMaximumMana()));
	}

	public void resurrect(final CSimulation simulation) {
		simulation.getWorldCollision().removeUnit(this);new CUnitResurrectPart1(this, simulation).run();
	}





	public CBehaviorMove getMoveBehavior() {
		return this.moveBehavior;
	}

	public void setMoveBehavior(final CBehaviorMove moveBehavior) {
		this.moveBehavior = moveBehavior;
	}

	public CBehaviorAttack getAttackBehavior() {
		return this.attackBehavior;
	}

	public void setAttackBehavior(final CBehaviorAttack attackBehavior) {
		this.attackBehavior = attackBehavior;
	}

	public void setAttackMoveBehavior(final CBehaviorAttackMove attackMoveBehavior) {
		this.attackMoveBehavior = attackMoveBehavior;
	}

	public CBehaviorAttackMove getAttackMoveBehavior() {
		return this.attackMoveBehavior;
	}

	public CBehaviorStop getStopBehavior() {
		return this.stopBehavior;
	}

	public void setFollowBehavior(final CBehaviorFollow followBehavior) {
		this.followBehavior = followBehavior;
	}

	public void setPatrolBehavior(final CBehaviorPatrol patrolBehavior) {
		this.patrolBehavior = patrolBehavior;
	}

	public void setHoldPositionBehavior(final CBehaviorHoldPosition holdPositionBehavior) {
		this.holdPositionBehavior = holdPositionBehavior;
	}

	public void setBoardTransportBehavior(final CBehaviorBoardTransport boardTransportBehavior) {
		this.boardTransportBehavior = boardTransportBehavior;
	}

	public CBehaviorFollow getFollowBehavior() {
		return this.followBehavior;
	}

	public CBehaviorPatrol getPatrolBehavior() {
		return this.patrolBehavior;
	}

	public CBehaviorHoldPosition getHoldPositionBehavior() {
		return this.holdPositionBehavior;
	}

	public CBehaviorBoardTransport getBoardTransportBehavior() {
		return this.boardTransportBehavior;
	}

	public CBehavior pollNextOrderBehavior(final CSimulation game) {
		if (this.defaultBehavior != this.stopBehavior) {
			// kind of a stupid hack, meant to align in feel with some behaviors that were
			// observed on War3
			return this.defaultBehavior;
		}
		if (this.interruptedBehavior != null) {
			return this.interruptedBehavior;
		}
		final COrder order = this.orderQueue.poll();final CUnitPollNextOrderBehaviorPart3 _s45h = new CUnitPollNextOrderBehaviorPart3(this, order, game);
_s45h.run();
CBehavior nextOrderBehavior = _s45h.nextOrderBehavior;
		return nextOrderBehavior;
	}

	public boolean isMoving() {
		return getCurrentBehavior() instanceof CBehaviorMove;
	}

	public void setConstructing(final boolean constructing) {
		this.constructing = constructing;
		if (constructing) {
			this.unitAnimationListener.playAnimation(true, PrimaryTag.BIRTH, SequenceUtils.EMPTY, 0.0f, true);
		}
	}

	public void setConstructingPaused(final boolean constructingPaused) {
		this.constructingPaused = constructingPaused;
	}

	public void setConstructionProgress(final float constructionProgress) {
		this.constructionProgress = constructionProgress;
	}

	public boolean isConstructing() {
		return this.constructing && (this.upgradeIdType == null);
	}

	public boolean isConstructingPaused() {
		return this.constructingPaused;
	}

	public boolean isUpgrading() {
		return this.constructing && (this.upgradeIdType != null);
	}

	public War3ID getUpgradeIdType() {
		return this.upgradeIdType;
	}

	public boolean isConstructingOrUpgrading() {
		return this.constructing;
	}

	public float getConstructionProgress() {
		return this.constructionProgress;
	}

	public void setHidden(final boolean hidden) {
		this.hidden = hidden;new CUnitSetHiddenPart1(this).run();
	}

	public void setPaused(final boolean paused) {
		this.paused = paused;
	}

	public boolean isPaused() {
		return this.paused;
	}

	public void setAcceptingOrders(final boolean acceptingOrders) {
		this.acceptingOrders = acceptingOrders;
	}

	public boolean isHidden() {
		return this.hidden;
	}

	public void setInvulnerable(final boolean invulnerable) {
		this.invulnerable = invulnerable;
	}

	@Override
	public boolean isInvulnerable() {
		return this.invulnerable;
	}

	public void setWorker(final CUnit unit, final boolean inside) {
		this.worker = unit;new CUnitSetWorkerPart1(this, inside).run();
	}

	public CUnit getWorker() {
		return this.worker;
	}

	public void addPowerWorker() {
		this.powerWorkers++;
	}

	public void removePowerWorker() {
		this.powerWorkers--;
	}

	public int getPowerWorkers() {
		return this.powerWorkers;
	}

	 void nudgeAround(final CSimulation simulation, final CUnit structure) {
		setPointAndCheckUnstuck(structure.getX(), structure.getY(), simulation);
	}

	void s45SuperSetLife(final CSimulation simulation, final float life) { super.setLife(simulation, life); }
	@Override
	public void setLife(final CSimulation simulation, final float life) {
		final boolean wasDead = isDead();new CUnitSetLifePart1(this, life, wasDead, simulation).run();
	}

	private boolean queue(final CSimulation game, final War3ID rawcode, final QueueItemType queueItemType) {
		for (int i = 0; i < this.buildQueue.length; i++) {
			if (this.buildQueue[i] == null) {
				setBuildQueueItem(game, i, rawcode, queueItemType);
				if ((queueItemType == QueueItemType.UNIT) || (queueItemType == QueueItemType.RESEARCH)
						|| (queueItemType == QueueItemType.SACRIFICE)) {
					final CPlayer player = game.getPlayer(this.playerIndex);new CUnitQueuePart1(this, player, rawcode).run();
				}
				return true;
			}
		}
		return false;
	}

	public War3ID[] getBuildQueue() {
		return this.buildQueue;
	}

	public QueueItemType[] getBuildQueueTypes() {
		return this.buildQueueTypes;
	}

	public boolean isBuildQueueActive() {
		return this.buildQueueTypes[0] != null;
	}

	public float getBuildQueueTimeRemaining(final CSimulation simulation) {
		if (!isBuildQueueActive()) {
			return 0;
		}
				{
			final Object _sw69 = this.buildQueueTypes[0];
				if ((((Enum<?>) _sw69).name().equals("RESEARCH"))) {
					 {
								final War3ID rawcode = this.buildQueue[0];final CUnitGetBuildQueueTimeRemainingPart3 _s45p2 = new CUnitGetBuildQueueTimeRemainingPart3(this, rawcode, simulation);
_s45p2.run();
CUpgradeType trainedUnitType = _s45p2.trainedUnitType;
								return trainedUnitType.getBuildTime(simulation.getPlayer(this.playerIndex).getTechtreeUnlocked(rawcode));
							}

				}
				else if ((((Enum<?>) _sw69).name().equals("SACRIFICE")) || (((Enum<?>) _sw69).name().equals("UNIT"))) {
					 {
								final CUnitType trainedUnitType = simulation.getUnitData().getUnitType(this.buildQueue[0]);
								return trainedUnitType.getBuildTime();
							}

				}
				else if ((((Enum<?>) _sw69).name().equals("HERO_REVIVE"))) {
					 {
								final CUnit hero = simulation.getUnit(this.buildQueue[0].getValue());final CUnitGetBuildQueueTimeRemainingPart2 _s45p3 = new CUnitGetBuildQueueTimeRemainingPart2(this, hero);
_s45p3.run();
CUnitType trainedUnitType = _s45p3.trainedUnitType;
								return simulation.getGameplayConstants().getHeroReviveTime(trainedUnitType.getBuildTime(),
										hero.getHeroData().getHeroLevel());
							}

				}
				else {

								return 0;

				}
		}
	}

	public void cancelBuildQueueItem(final CSimulation game, final int cancelIndex) {
new CUnitMethodsPart10(this).run(game, cancelIndex);
}

	public void setBuildQueueItem(final CSimulation game, final int index, final War3ID rawcode,
			final QueueItemType queueItemType) {
		this.buildQueue[index] = rawcode;final CUnitSetBuildQueueItemPart4 _s45p1 = new CUnitSetBuildQueueItemPart4(this, index);
_s45p1.run();
CPlayer player = _s45p1.player;
		if (index == 0) {
			this.queuedUnitFoodPaid = true;
			if (rawcode != null) {
				if (queueItemType == QueueItemType.UNIT) {
					final CUnitType unitType = game.getUnitData().getUnitType(this.buildQueue[index]);
					if (unitType.getFoodUsed() != 0) {
						final int newFoodUsed = player.getFoodUsed() + unitType.getFoodUsed();
						if (newFoodUsed <= player.getFoodCap()) {
							player.setFoodUsed(newFoodUsed);
						}
						else {
							this.queuedUnitFoodPaid = false;new CUnitSetBuildQueueItemPart1(this, rawcode, game, player).run();
						}
					}
				}
				else if (queueItemType == QueueItemType.HERO_REVIVE) {
					final CUnitType unitType = game.getUnit(this.buildQueue[index].getValue()).getUnitType();
					if (unitType.getFoodUsed() != 0) {
						final int newFoodUsed = player.getFoodUsed() + unitType.getFoodUsed();
						if (newFoodUsed <= player.getFoodCap()) {
							player.setFoodUsed(newFoodUsed);
						}
						else {
							this.queuedUnitFoodPaid = false;new CUnitSetBuildQueueItemPart3(this, game).run();
						}
					}
				}
			}
		}
	}

	public void queueTrainingUnit(final CSimulation game, final War3ID rawcode) {
		if (queue(game, rawcode, QueueItemType.UNIT)) {
			final CPlayer player = game.getPlayer(this.playerIndex);final CUnitQueueTrainingUnitPart2 _s45h = new CUnitQueueTrainingUnitPart2(this, rawcode, game);
_s45h.run();
boolean isHeroType = _s45h.isHeroType;

			if (isHeroType && (player.getHeroTokens() > 0)) {
				player.setHeroTokens(player.getHeroTokens() - 1);
			}
			else {
				player.chargeFor(unitType);
			}
		}
	}

	public void queueSacrificingUnit(final CSimulation game, final War3ID rawcode, final CUnit sacrifice) {
		if (queue(game, rawcode, QueueItemType.SACRIFICE)) {
			sacrifice.setHidden(true);final CUnitQueueSacrificingUnitPart3 _s45h = new CUnitQueueSacrificingUnitPart3(this, sacrifice, rawcode, game);
_s45h.run();
CUnitQueueSacrificingUnitPart2 _s45h18 = _s45h._s45h18;boolean isHeroType = _s45h.isHeroType;CPlayer player = _s45h18.player;CUnitType unitType = _s45h18.unitType;
			if (isHeroType && (player.getHeroTokens() > 0)) {
				player.setHeroTokens(player.getHeroTokens() - 1);
			}
			else {
				player.chargeFor(unitType);
			}
		}
	}

	public void queueRevivingHero(final CSimulation game, final CUnit hero) {
		if (queue(game, new War3ID(hero.getHandleId()), QueueItemType.HERO_REVIVE)) {
			hero.getHeroData().setReviving(true);new CUnitQueueRevivingHeroPart1(this, hero, game).run();
		}
	}

	public void queueResearch(final CSimulation game, final War3ID rawcode) {
		if (queue(game, rawcode, QueueItemType.RESEARCH)) {
			final CPlayer player = game.getPlayer(this.playerIndex);new CUnitQueueResearchPart1(this, player, rawcode, game).run();
		}
	}



	public void setRallyPoint(final AbilityTarget target) {
		this.rallyPoint = target;new CUnitSetRallyPointPart1(this).run();
	}

	public void internalPublishHeroStatsChanged() {
		this.stateNotifier.heroStatsChanged();
	}

	public AbilityTarget getRallyPoint() {
		return this.rallyPoint;
	}



	@Override
	public <T> T visit(final AbilityTargetVisitor<T> visitor) {
		return visitor.accept(this);
	}

	@Override
	public <T> T visit(final CWidgetVisitor<T> visitor) {
		return visitor.accept(this);
	}



	public int getFoodMade() {
		return this.foodMade;
	}

	public int getFoodUsed() {
		return this.foodUsed;
	}

	public int setFoodMade(final int foodMade) {
		final int delta = foodMade - this.foodMade;new CUnitSetFoodMadePart1(this, foodMade).run();
		return delta;
	}

	public int setFoodUsed(final int foodUsed) {
		final int delta = foodUsed - this.foodUsed;new CUnitSetFoodUsedPart1(this, foodUsed).run();
		return delta;
	}

	public void setDefaultBehavior(final CBehavior defaultBehavior) {
		this.defaultBehavior = defaultBehavior;
	}

	public CAbilityGoldMinable getGoldMineData() {
		for (final CAbility ability : this.abilities) {
			if (ability instanceof CAbilityGoldMinable) {
				return (CAbilityGoldMinable) ability;
			}
		}
		return null;
	}

	public CAbilityOverlayedMine getOverlayedGoldMineData() {
		for (final CAbility ability : this.abilities) {
			if (ability instanceof CAbilityOverlayedMine) {
				return (CAbilityOverlayedMine) ability;
			}
		}
		return null;
	}

	public int getGold() {
		for (final CAbility ability : this.abilities) {
			if (ability instanceof CAbilityGoldMinable) {
				return ((CAbilityGoldMinable) ability).getGold();
			}
			if (ability instanceof CAbilityOverlayedMine) {
				return ((CAbilityOverlayedMine) ability).getGold();
			}
		}
		return 0;
	}

	public void setGold(final int goldAmount) {
		for (final CAbility ability : this.abilities) {
			if (ability instanceof CAbilityGoldMinable) {
				((CAbilityGoldMinable) ability).setGold(goldAmount);
			}
			if (ability instanceof CAbilityOverlayedMine) {
				((CAbilityOverlayedMine) ability).setGold(goldAmount);
			}
		}
	}

	public Queue<COrder> getOrderQueue() {
		return this.orderQueue;
	}

	public COrder getCurrentOrder() {
		return this.lastStartedOrder;
	}

	public CAbilityHero getHeroData() {
		for (final CAbility ability : this.abilities) {
			if (ability instanceof CAbilityHero) {
				return (CAbilityHero) ability;
			}
		}
		return null;
	}

	public CAbilityRoot getRootData() {
		for (final CAbility ability : this.abilities) {
			if (ability instanceof CAbilityRoot) {
				return (CAbilityRoot) ability;
			}
		}
		return null;
	}

	public CAbilityInventory getInventoryData() {
		for (final CAbility ability : this.abilities) {
			if (ability instanceof CAbilityInventory) {
				return (CAbilityInventory) ability;
			}
		}
		return null;
	}

	public CAbilityNeutralBuilding getNeutralBuildingData() {
		for (final CAbility ability : this.abilities) {
			if (ability instanceof CAbilityNeutralBuilding) {
				return (CAbilityNeutralBuilding) ability;
			}
		}
		return null;
	}

	public CAbilityCargoHold getCargoData() {
		for (final CAbility ability : this.abilities) {
			if (ability instanceof CAbilityCargoHold) {
				return (CAbilityCargoHold) ability;
			}
		}
		return null;
	}

	public void setUnitSpecificAttacks(final List<CUnitAttack> unitSpecificAttacks) {
		this.unitSpecificAttacks = unitSpecificAttacks;
	}

	public void setUnitSpecificCurrentAttacks(final List<CUnitAttack> unitSpecificCurrentAttacks) {
		this.unitSpecificCurrentAttacks = unitSpecificCurrentAttacks;new CUnitSetUnitSpecificCurrentAttacksPart1(this).run();
	}

	public List<CUnitAttack> getUnitSpecificAttacks() {
		return this.unitSpecificAttacks;
	}

	public List<CUnitAttack> getCurrentAttacks() {
		if (this.disableAttacks) {
			return Collections.emptyList();
		}
		if (this.unitSpecificCurrentAttacks != null) {
			return this.unitSpecificCurrentAttacks;
		}
		return Collections.emptyList();
	}

	public void setDisableAttacks(final boolean disableAttacks) {
		this.disableAttacks = disableAttacks;new CUnitSetDisableAttacksPart1(this).run();
	}

	public boolean isDisableAttacks() {
		return this.disableAttacks;
	}

	public void onPickUpItem(final CSimulation game, final CItem item, final boolean playUserUISounds) {
		this.stateNotifier.inventoryChanged();new CUnitOnPickUpItemPart1(this, item, playUserUISounds, game).run();
	}

	public void onDropItem(final CSimulation game, final CItem droppedItem, final boolean playUserUISounds) {
		this.stateNotifier.inventoryChanged();
		if (playUserUISounds) {
			game.unitDropItemEvent(this, droppedItem);
		}
	}

	public boolean isInRegion(final CRegion region) {
		return this.containingRegions.contains(region);
	}

	@Override
	public float getMaxLife() {
		return this.maximumLife;
	}



	public boolean isBuilding() {
		return this.structure;
	}

	public void setStructure(final boolean flag) {
		this.structure = flag;
	}

	public void onRemove(final CSimulation simulation) {
		final CPlayer player = simulation.getPlayer(this.playerIndex);new CUnitOnRemovePart1(this, simulation, player).run();
	}





	public void cancelUpgrade(final CSimulation game) {
		final CPlayer player = game.getPlayer(this.playerIndex);new CUnitCancelUpgradePart1(this, player, game).run();
	}

	public void beginUpgrade(final CSimulation game, final War3ID rawcode) {
		this.upgradeIdType = rawcode;new CUnitBeginUpgradePart1(this, rawcode, game).run();
	}

	public void setUnitState(final CSimulation game, final CUnitState whichUnitState, final float value) {
				{
			final Object _sw66 = whichUnitState;
				if ((((Enum<?>) _sw66).name().equals("LIFE"))) {

								setLife(game, value);


				}
				else if ((((Enum<?>) _sw66).name().equals("MANA"))) {

								setMana(value);


				}
				else if ((((Enum<?>) _sw66).name().equals("MAX_LIFE"))) {

								setMaximumLife((int) value);


				}
				else if ((((Enum<?>) _sw66).name().equals("MAX_MANA"))) {

								setMaximumMana((int) value);


				}
		}
	}

	public float getUnitState(final CSimulation game, final CUnitState whichUnitState) {
				{
			final Object _sw65 = whichUnitState;
				if ((((Enum<?>) _sw65).name().equals("LIFE"))) {

								return getLife();

				}
				else if ((((Enum<?>) _sw65).name().equals("MANA"))) {

								return getMana();

				}
				else if ((((Enum<?>) _sw65).name().equals("MAX_LIFE"))) {

								return getMaximumLife();

				}
				else if ((((Enum<?>) _sw65).name().equals("MAX_MANA"))) {

								return getMaximumMana();

				}
		}
		return 0;
	}

	public boolean isUnitType(final CUnitTypeJass whichUnitType) {
return new CUnitMethodsPart6(this).run(whichUnitType);
}

	public void addCheesyStateModBuff(final CSimulation game, final StateModBuffType type) {
		// this might be less efficient than the original state mod buff system,
		// and cannot access the Detector Levels, etc, with the value
		addStateModBuff(new StateModBuff(type, CHEESY_UNIQUE_NUMBER));new CUnitAddCheesyStateModBuffPart1(this, game, type).run();
	}

	public boolean removeCheesyStateModBuff(final CSimulation game, final StateModBuffType type) {
		// this might be less efficient than the original state mod buff system,
		// and cannot access the Detector Levels, etc, with the value
		StateModBuff toRemove = null;
		for (final StateModBuff stateModBuff : this.stateModBuffs) {
			if ((stateModBuff.getBuffType() == type) && (stateModBuff.getValue() == CHEESY_UNIQUE_NUMBER)) {
				toRemove = stateModBuff;
				break;
			}
		}
		if (toRemove != null) {
			removeStateModBuff(toRemove);new CUnitRemoveCheesyStateModBuffPart1(this, type, game).run();
			return true;
		}
		return false;
	}

	public boolean addUnitType(final CSimulation game, final CUnitTypeJass whichUnitType) {
return new CUnitMethodsPart7(this).run(game, whichUnitType);
}

	public boolean removeUnitType(final CSimulation game, final CUnitTypeJass whichUnitType) {
return new CUnitMethodsPart8(this).run(game, whichUnitType);
}

	public int getTriggerEditorCustomValue() {
		return this.triggerEditorCustomValue;
	}

	public void setTriggerEditorCustomValue(final int triggerEditorCustomValue) {
		this.triggerEditorCustomValue = triggerEditorCustomValue;
	}

	public static String maybeMeaningfulName(final CUnit unit) {
		if (unit == null) {
			return "null";
		}
		return unit.getUnitType().getName();
	}

	public void fireCooldownsChangedEvent() {
		this.stateNotifier.ordersChanged();
	}

	public int getAbilityLevel(final War3ID abilityId) {
		final CLevelingAbility ability = getAbility(GetAbilityByRawcodeVisitor.getInstance().reset(abilityId));
		if (ability == null) {
			return 0;
		}
		else {
			return ability.getLevel();
		}
	}

	public boolean chargeMana(final int manaCost) {
		if (this.mana >= manaCost) {
			setMana(this.mana - manaCost);
			return true;
		}
		return false;
	}

	public void fireSpellEvents(final CSimulation game, final JassGameEventsWar3 eventId, final CAbility ability,
			final AbilityTarget target) {
		if (target == null) {
			fireSpellEventsNoTarget(game, eventId, ability);
		}
		else {
			target.visit(new CUnitAnon701(CUnit.this, ability, eventId, game));
		}
	}

	public void fireSpellEventsNoTarget(final CSimulation game, final JassGameEventsWar3 eventId,
			final CAbility ability) {
		final List<CWidgetEvent> eventList = getEventList(eventId);new CUnitFireSpellEventsNoTargetPart1(this, eventId, eventList, ability, game).run();
	}

	public void fireSpellEventsPointTarget(final CSimulation game, final JassGameEventsWar3 eventId,
			final CAbility ability, final AbilityPointTarget target) {
		final List<CWidgetEvent> eventList = getEventList(eventId);new CUnitFireSpellEventsPointTargetPart1(this, target, game, eventId, eventList, ability).run();
	}

	public void fireSpellEventsUnitTarget(final CSimulation game, final JassGameEventsWar3 eventId,
			final CAbility ability, final CUnit target) {
		final List<CWidgetEvent> eventList = getEventList(eventId);new CUnitFireSpellEventsUnitTargetPart1(this, ability, target, game, eventId, eventList).run();
	}

	public void fireSpellEventsItemTarget(final CSimulation game, final JassGameEventsWar3 eventId,
			final CAbility ability, final CItem target) {
		final List<CWidgetEvent> eventList = getEventList(eventId);new CUnitFireSpellEventsItemTargetPart1(this, eventList, game, target, ability, eventId).run();
	}

	public void fireSpellEventsDestructableTarget(final CSimulation game, final JassGameEventsWar3 eventId,
			final CAbility ability, final CDestructable target) {
		final List<CWidgetEvent> eventList = getEventList(eventId);new CUnitFireSpellEventsDestructableTargetPart1(this, eventList, game, eventId, ability, target).run();
	}

	 JassGameEventsWar3 unitSpellEventToPlayerEvent(final JassGameEventsWar3 eventId) {
				{
			final Object _sw61 = eventId;
				if ((((Enum<?>) _sw61).name().equals("EVENT_UNIT_SPELL_CAST"))) {

								return JassGameEventsWar3.EVENT_PLAYER_UNIT_SPELL_CAST;

				}
				else if ((((Enum<?>) _sw61).name().equals("EVENT_UNIT_SPELL_CHANNEL"))) {

								return JassGameEventsWar3.EVENT_PLAYER_UNIT_SPELL_CHANNEL;

				}
				else if ((((Enum<?>) _sw61).name().equals("EVENT_UNIT_SPELL_EFFECT"))) {

								return JassGameEventsWar3.EVENT_PLAYER_UNIT_SPELL_EFFECT;

				}
				else if ((((Enum<?>) _sw61).name().equals("EVENT_UNIT_SPELL_FINISH"))) {

								return JassGameEventsWar3.EVENT_PLAYER_UNIT_SPELL_FINISH;

				}
				else if ((((Enum<?>) _sw61).name().equals("EVENT_UNIT_SPELL_ENDCAST"))) {

								return JassGameEventsWar3.EVENT_PLAYER_UNIT_SPELL_ENDCAST;

				}
				else {

								return null;

				}
		}
	}

	public void firePickUpItemEvents(final CSimulation game, final CItem item) {
		final List<CWidgetEvent> eventList = getEventList(JassGameEventsWar3.EVENT_UNIT_PICKUP_ITEM);new CUnitFirePickUpItemEventsPart1(this, eventList).run();
	}

	public void fireOrderEvents(final CSimulation game, final COrderNoTarget order) {
		final List<CWidgetEvent> eventList = getEventList(JassGameEventsWar3.EVENT_UNIT_ISSUED_ORDER);new CUnitFireOrderEventsPart3(this, game, eventList, order).run();
	}

	public void fireOrderEvents(final CSimulation game, final COrderTargetPoint order) {
		final List<CWidgetEvent> eventList = getEventList(JassGameEventsWar3.EVENT_UNIT_ISSUED_POINT_ORDER);new CUnitFireOrderEventsPart2(this, game, eventList, order).run();
	}

	public void fireOrderEvents(final CSimulation game, final COrderTargetWidget order) {
		final List<CWidgetEvent> eventList = getEventList(JassGameEventsWar3.EVENT_UNIT_ISSUED_TARGET_ORDER);new CUnitFireOrderEventsPart1(this, game, eventList, order).run();
	}

	public void fireConstructFinishEvents(final CSimulation game) {
		final CUnit constructingUnit = this.worker;new CUnitFireConstructFinishEventsPart1(this, game, constructingUnit).run();
	}

	public void fireTrainFinishEvents(final CSimulation game, final CUnit trainedUnit) {
		final List<CWidgetEvent> eventList = getEventList(JassGameEventsWar3.EVENT_UNIT_TRAIN_FINISH);new CUnitFireTrainFinishEventsPart1(this, game, eventList, trainedUnit).run();
	}

	public void fireResearchFinishEvents(final CSimulation game, final War3ID researched) {
		final List<CWidgetEvent> eventList = getEventList(JassGameEventsWar3.EVENT_UNIT_RESEARCH_FINISH);new CUnitFireResearchFinishEventsPart1(this, game, researched, eventList).run();
	}

	public boolean isHero() {
		return getHeroData() != null; // in future maybe do this with better performance
	}

	public boolean isUnitAlly(final CPlayer whichPlayer) {
		return whichPlayer.hasAlliance(getPlayerIndex(), CAllianceType.PASSIVE);
	}

	public ResourceType backToWork(final CSimulation game, final ResourceType defaultResourceType) {
return new CUnitMethodsPart9(this).run(game, defaultResourceType);
}

	public void notifyAttacksChanged() {
		this.stateNotifier.attacksChanged();
	}

	public void notifyOrdersChanged() {
		this.stateNotifier.ordersChanged();
	}

	public void setConstructionConsumesWorker(final boolean constructionConsumesWorker) {
		this.constructionConsumesWorker = constructionConsumesWorker;
	}

	public boolean isConstructionConsumesWorker() {
		return this.constructionConsumesWorker;
	}

	public CDefenseType getDefenseType() {
		return this.defenseType;
	}

	public void setDefenseType(final CDefenseType defenseType) {
		this.defenseType = defenseType;
	}

	public void updateFogOfWar(final CSimulation game) {
new CUnitMethodsPart12(this).run(game);
}

	public void setExplodesOnDeath(final boolean explodesOnDeath) {
		this.explodesOnDeath = explodesOnDeath;
	}

	public void setExplodesOnDeathBuffId(final War3ID explodesOnDeathBuffId) {
		this.explodesOnDeathBuffId = explodesOnDeathBuffId;
	}

	public boolean isExplodesOnDeath() {
		return this.explodesOnDeath;
	}

	public List<CUnitAttackPreDamageListener> getPreDamageListenersForPriority(
			final CUnitAttackPreDamageListenerPriority priority) {
		return this.preDamageListeners.get(priority);
	}

	public void addPreDamageListener(final CUnitAttackPreDamageListenerPriority priority,
			final CUnitAttackPreDamageListener listener) {
		List<CUnitAttackPreDamageListener> list = this.preDamageListeners.get(priority);new CUnitAddPreDamageListenerPart1(this, list, listener).run();
	}

	public void removePreDamageListener(final CUnitAttackPreDamageListenerPriority priority,
			final CUnitAttackPreDamageListener listener) {
		final List<CUnitAttackPreDamageListener> list = this.preDamageListeners.get(priority);
		if (list != null) {
			list.remove(listener);
		}
	}

	public List<CUnitBehaviorChangeListener> getBehaviorChangeListeners() {
		return this.behaviorChangeListeners;
	}

	public void addBehaviorChangeListener(final CUnitBehaviorChangeListener listener) {
new CUnitMethodsPart5(this).run(listener);
}

	public void removeBehaviorChangeListener(final CUnitBehaviorChangeListener listener) {
		this.behaviorChangeListeners.remove(listener);
	}

	public void addDamageTakenModificationListener(final CUnitAttackDamageTakenModificationListener listener) {
		this.damageTakenModificationListeners.add(0, listener);
	}

	public void removeDamageTakenModificationListener(final CUnitAttackDamageTakenModificationListener listener) {
		this.damageTakenModificationListeners.remove(listener);
	}

	public void addFinalDamageTakenModificationListener(
			final CUnitAttackFinalDamageTakenModificationListener listener) {
		this.finalDamageTakenModificationListeners.add(0, listener);
	}

	public void removeFinalDamageTakenModificationListener(
			final CUnitAttackFinalDamageTakenModificationListener listener) {
		this.finalDamageTakenModificationListeners.remove(listener);
	}

	public void addDamageTakenListener(final CUnitAttackDamageTakenListener listener) {
		this.damageTakenListeners.add(0, listener);
	}

	public void removeDamageTakenListener(final CUnitAttackDamageTakenListener listener) {
		this.damageTakenListeners.remove(listener);
	}

	public List<CUnitDeathReplacementEffect> getDeathReplacementEffectsForPriority(
			final CUnitDeathReplacementEffectPriority priority) {
		return this.deathReplacementEffects.get(priority);
	}

	public void addDeathReplacementEffect(final CUnitDeathReplacementEffectPriority priority,
			final CUnitDeathReplacementEffect listener) {
		List<CUnitDeathReplacementEffect> list = this.deathReplacementEffects.get(priority);new CUnitAddDeathReplacementEffectPart1(this, listener, list).run();
	}

	public void removeDeathReplacementEffect(final CUnitDeathReplacementEffectPriority priority,
			final CUnitDeathReplacementEffect listener) {
		final List<CUnitDeathReplacementEffect> list = this.deathReplacementEffects.get(priority);
		if (list != null) {
			list.remove(listener);
		}
	}

	public void addEvasionListener(final CUnitAttackEvasionListener listener) {
		this.evasionListeners.add(0, listener);
	}

	public void removeEvasionListener(final CUnitAttackEvasionListener listener) {
		this.evasionListeners.remove(listener);
	}

	public void addAttackProjReactionListener(final CUnitAttackProjReactionListener listener) {
		this.attackProjReactionListeners.add(0, listener);
	}

	public void removeAttackProjReactionListener(final CUnitAttackProjReactionListener listener) {
		this.attackProjReactionListeners.remove(listener);
	}

	public void addAbilityProjReactionListener(final CUnitAbilityProjReactionListener listener) {
		this.abilityProjReactionListeners.add(0, listener);
	}

	public void removeAbilityProjReactionListener(final CUnitAbilityProjReactionListener listener) {
		this.abilityProjReactionListeners.remove(listener);
	}

	public void addAbilityEffectReactionListener(final CUnitAbilityEffectReactionListener listener) {
		this.abilityEffectReactionListeners.add(0, listener);
	}

	public void removeAbilityEffectReactionListener(final CUnitAbilityEffectReactionListener listener) {
		this.abilityEffectReactionListeners.remove(listener);
	}

	public List<CUnitAttackPostDamageListener> getPostDamageListeners() {
		return this.postDamageListeners;
	}

	public void addPostDamageListener(final CUnitAttackPostDamageListener listener) {
		this.postDamageListeners.add(0, listener);
	}

	public void removePostDamageListener(final CUnitAttackPostDamageListener listener) {
		this.postDamageListeners.remove(listener);
	}

	public void beginCooldown(final CSimulation game, final War3ID abilityId, final float cooldownDuration) {
		final int gameTurnTick = game.getGameTurnTick();new CUnitBeginCooldownPart1(this, gameTurnTick, cooldownDuration, abilityId).run();
	}

	public int getCooldownRemainingTicks(final CSimulation game, final War3ID abilityId) {
		final int expireTime = this.rawcodeToCooldownExpireTime.get(abilityId.getValue(), -1);final CUnitGetCooldownRemainingTicksPart4 _s45h = new CUnitGetCooldownRemainingTicksPart4(this, game);
_s45h.run();
int gameTurnTick = _s45h.gameTurnTick;
		if ((expireTime == -1) || (expireTime <= gameTurnTick)) {
			return 0;
		}
		return expireTime - gameTurnTick;
	}

	public int getCooldownLengthDisplayTicks(final CSimulation game, final War3ID abilityId) {
		final int startTime = this.rawcodeToCooldownStartTime.get(abilityId.getValue(), -1);final CUnitGetCooldownLengthDisplayTicksPart4 _s45h = new CUnitGetCooldownLengthDisplayTicksPart4(this, abilityId);
_s45h.run();
int expireTime = _s45h.expireTime;
		if ((startTime == -1) || (expireTime == -1)) {
			return 0;
		}
		return expireTime - startTime;
	}

	public boolean isRaisable() {
		return this.raisable;
	}

	public boolean isDecays() {
		return this.decays;
	}

	public boolean isNoUnitCollision() {
		return this.noUnitCollision;
	}

	public boolean isNoBuildingCollision() {
		return this.noBuildingCollision;
	}

	public void setRaisable(final boolean raisable) {
		this.raisable = raisable;
	}

	public void setDecays(final boolean decays) {
		this.decays = decays;
	}

	public void setMagicImmune(final boolean magicImmune) {
		this.magicImmune = magicImmune;
	}

	public boolean isMagicImmune() {
		return this.magicImmune;
	}

	public boolean isFalseDeath() {
		return this.falseDeath;
	}

	public void setFalseDeath(final boolean falseDeath) {
		this.falseDeath = falseDeath;
	}

	public void setAutocastAbility(final CAutocastAbility autocastAbility) {
		if (this.autocastAbility != null) {
			this.autocastAbility.setAutoCastOff();
		}
		this.autocastAbility = autocastAbility;
	}

	public boolean isVisible(final CSimulation simulation, final int toPlayerIndex) {
		final CPlayer toPlayer = simulation.getPlayer(toPlayerIndex);
		if (((toPlayerIndex == this.playerIndex) || toPlayer.hasAlliance(this.playerIndex, CAllianceType.SHARED_VISION))
				&& ((simulation.isDay() ? this.unitType.getSightRadiusDay()
						: this.unitType.getSightRadiusNight()) > 0)) {
			return true;
		}
		if ((this.invisLevels > 0) && ((this.detections & (1 << toPlayerIndex)) == 0)) {
			return toPlayer.getFogOfWar().isDetecting(simulation, simulation.getPathingGrid(), getX(), getY(),
					this.invisLevels);
		}
		return toPlayer.getFogOfWar().isVisible(simulation, simulation.getPathingGrid(), getX(), getY());
	}


}
