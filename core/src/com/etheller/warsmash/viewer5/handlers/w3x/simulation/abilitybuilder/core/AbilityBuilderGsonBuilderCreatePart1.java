package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.ability.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.buff.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.destructable.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.events.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.floatingtext.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.gamestate.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.item.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.player.ABActionGiveResourcesToPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.player.ABActionSetAbilityEnabledForPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.projectile.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.stats.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.structural.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.timer.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unit.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unit.animation.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unit.art.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unit.movement.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unitgroup.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unitlisteners.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unitlisteners.internalActions.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unitlisteners.internalCallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unitlisteners.internalConditions.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unitqueue.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.unitstate.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.action.vision.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.abilitycallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.booleancallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.buffcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.destructable.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.destructablebuff.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.enumcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.eventcallbacks.timeeventcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.floatcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.fxcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.idcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.integercallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.listenercallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.locationcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.longcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.orderid.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.player.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.projectile.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.statbuffcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.statemodcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.stringcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.targetcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.timercallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.unitcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.unitgroupcallbacks.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.unitqueue.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.visionmodifier.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.widget.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.ability.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.comparison.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.game.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.item.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.logical.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.numeric.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.timer.*;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.condition.unit.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.typeadapters.RuntimeTypeAdapterFactory;

public class AbilityBuilderGsonBuilderCreatePart1 {
	public RuntimeTypeAdapterFactory<ABAction> actionTypeFactory;
	public GsonBuilder gsonBuilder;
	public RuntimeTypeAdapterFactory<ABUnitGroupCallback> unitGroupCallbackTypeFactory;

	public AbilityBuilderGsonBuilderCreatePart1(final RuntimeTypeAdapterFactory<ABAction> actionTypeFactory, final GsonBuilder gsonBuilder) {

		this.actionTypeFactory = actionTypeFactory;
		this.gsonBuilder = gsonBuilder;

	}

	public void run() {

		AbilityBuilderGsonBuilder.registerActions(actionTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(actionTypeFactory);

		final RuntimeTypeAdapterFactory<ABCallback> callbackTypeFactory = RuntimeTypeAdapterFactory.of(ABCallback.class,
				"type");
		AbilityBuilderGsonBuilder.registerAbilityCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerAbilityEffectReactionListenerCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerAbilityProjReactionListenerCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerAttackProjReactionListenerCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerAttackPostDamageListenerCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerAttackPreDamageListenerCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerBehaviorChangeListenerCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerBooleanCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerBuffCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerDamageTakenListenerCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerDamageTakenModificationListenerCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerDeathReplacementEffectCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerDestructableCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerDestructableBuffCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerEvasionListenerCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerFinalDamageTakenModificationListenerCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerFloatCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerGenericFloatCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerFxCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerIdCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerIntegerCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerLightningCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerLocationCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerLongCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerOrderIdCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerPlayerCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerProjectileCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerStatBuffCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerStateModBuffCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerStringCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerTargetCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerTimeOfDayEventCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerTimerCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerUnitCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerUnitGroupCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerUnitQueueCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerVisionModifierCallbacks(callbackTypeFactory);
		AbilityBuilderGsonBuilder.registerWidgetCallbacks(callbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(callbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABAbilityCallback> abilityCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABAbilityCallback.class, "type");
		AbilityBuilderGsonBuilder.registerAbilityCallbacks(abilityCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(abilityCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABAbilityEffectReactionListenerCallback> abilityEffectReactionListenerCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABAbilityEffectReactionListenerCallback.class, "type");
		AbilityBuilderGsonBuilder.registerAbilityEffectReactionListenerCallbacks(abilityEffectReactionListenerCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(abilityEffectReactionListenerCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABAbilityProjReactionListenerCallback> abilityProjReactionListenerCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABAbilityProjReactionListenerCallback.class, "type");
		AbilityBuilderGsonBuilder.registerAbilityProjReactionListenerCallbacks(abilityProjReactionListenerCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(abilityProjReactionListenerCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABAttackProjReactionListenerCallback> attackProjReactionListenerCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABAttackProjReactionListenerCallback.class, "type");
		AbilityBuilderGsonBuilder.registerAttackProjReactionListenerCallbacks(attackProjReactionListenerCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(attackProjReactionListenerCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABAttackPostDamageListenerCallback> attackPostDamageListenerCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABAttackPostDamageListenerCallback.class, "type");
		AbilityBuilderGsonBuilder.registerAttackPostDamageListenerCallbacks(attackPostDamageListenerCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(attackPostDamageListenerCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABAttackPreDamageListenerCallback> attackPreDamageListenerCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABAttackPreDamageListenerCallback.class, "type");
		AbilityBuilderGsonBuilder.registerAttackPreDamageListenerCallbacks(attackPreDamageListenerCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(attackPreDamageListenerCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABBehaviorChangeListenerCallback> behaviorChangeListenerCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABBehaviorChangeListenerCallback.class, "type");
		AbilityBuilderGsonBuilder.registerBehaviorChangeListenerCallbacks(behaviorChangeListenerCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(behaviorChangeListenerCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABBooleanCallback> booleanCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABBooleanCallback.class, "type");
		AbilityBuilderGsonBuilder.registerBooleanCallbacks(booleanCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(booleanCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABBuffCallback> buffCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABBuffCallback.class, "type");
		AbilityBuilderGsonBuilder.registerBuffCallbacks(buffCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(buffCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABDamageTakenListenerCallback> damageTakenListenerCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABDamageTakenListenerCallback.class, "type");
		AbilityBuilderGsonBuilder.registerDamageTakenListenerCallbacks(damageTakenListenerCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(damageTakenListenerCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABDamageTakenModificationListenerCallback> damageTakenModificationListenerCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABDamageTakenModificationListenerCallback.class, "type");
		AbilityBuilderGsonBuilder.registerDamageTakenModificationListenerCallbacks(damageTakenModificationListenerCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(damageTakenModificationListenerCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABDeathReplacementCallback> deathReplacementEffectCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABDeathReplacementCallback.class, "type");
		AbilityBuilderGsonBuilder.registerDeathReplacementEffectCallbacks(deathReplacementEffectCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(deathReplacementEffectCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABDestructableCallback> destructableCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABDestructableCallback.class, "type");
		AbilityBuilderGsonBuilder.registerDestructableCallbacks(destructableCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(destructableCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABDestructableBuffCallback> destructableBuffCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABDestructableBuffCallback.class, "type");
		AbilityBuilderGsonBuilder.registerDestructableBuffCallbacks(destructableBuffCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(destructableBuffCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABEvasionListenerCallback> evasionListenerCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABEvasionListenerCallback.class, "type");
		AbilityBuilderGsonBuilder.registerEvasionListenerCallbacks(evasionListenerCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(evasionListenerCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABFinalDamageTakenModificationListenerCallback> finalDamageTakenModificationListenerCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABFinalDamageTakenModificationListenerCallback.class, "type");
		AbilityBuilderGsonBuilder.registerFinalDamageTakenModificationListenerCallbacks(finalDamageTakenModificationListenerCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(finalDamageTakenModificationListenerCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABFloatCallback> floatCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABFloatCallback.class, "type");
		AbilityBuilderGsonBuilder.registerFloatCallbacks(floatCallbackTypeFactory);
		AbilityBuilderGsonBuilder.registerSpecialFloatCallbacks(floatCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(floatCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABFXCallback> fxCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABFXCallback.class, "type");
		AbilityBuilderGsonBuilder.registerFxCallbacks(fxCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(fxCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABIDCallback> idCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABIDCallback.class, "type");
		AbilityBuilderGsonBuilder.registerIdCallbacks(idCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(idCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABIntegerCallback> integerCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABIntegerCallback.class, "type");
		AbilityBuilderGsonBuilder.registerIntegerCallbacks(integerCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(integerCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABLightningCallback> lightningCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABLightningCallback.class, "type");
		AbilityBuilderGsonBuilder.registerLightningCallbacks(lightningCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(lightningCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABLocationCallback> locationCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABLocationCallback.class, "type");
		AbilityBuilderGsonBuilder.registerLocationCallbacks(locationCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(locationCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABLongCallback> longCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABLongCallback.class, "type");
		AbilityBuilderGsonBuilder.registerLongCallbacks(longCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(longCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABOrderIdCallback> orderIdCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABOrderIdCallback.class, "type");
		AbilityBuilderGsonBuilder.registerOrderIdCallbacks(orderIdCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(orderIdCallbackTypeFactory);


		final RuntimeTypeAdapterFactory<ABPlayerCallback> playerCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABPlayerCallback.class, "type");
		AbilityBuilderGsonBuilder.registerPlayerCallbacks(playerCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(playerCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABProjectileCallback> projectileCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABProjectileCallback.class, "type");
		AbilityBuilderGsonBuilder.registerProjectileCallbacks(projectileCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(projectileCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABNonStackingStatBuffCallback> statBuffCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABNonStackingStatBuffCallback.class, "type");
		AbilityBuilderGsonBuilder.registerStatBuffCallbacks(statBuffCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(statBuffCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABStateModBuffCallback> stateModBuffCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABStateModBuffCallback.class, "type");
		AbilityBuilderGsonBuilder.registerStateModBuffCallbacks(stateModBuffCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(stateModBuffCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABStringCallback> stringCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABStringCallback.class, "type");
		AbilityBuilderGsonBuilder.registerStringCallbacks(stringCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(stringCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABTargetCallback> targetCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABTargetCallback.class, "type");
		AbilityBuilderGsonBuilder.registerTargetCallbacks(targetCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(targetCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABTimeOfDayEventCallback> timeOfDayEventCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABTimeOfDayEventCallback.class, "type");
		AbilityBuilderGsonBuilder.registerTimeOfDayEventCallbacks(timeOfDayEventCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(timeOfDayEventCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABTimerCallback> timerCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABTimerCallback.class, "type");
		AbilityBuilderGsonBuilder.registerTimerCallbacks(timerCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(timerCallbackTypeFactory);

		final RuntimeTypeAdapterFactory<ABUnitCallback> unitCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABUnitCallback.class, "type");
		AbilityBuilderGsonBuilder.registerUnitCallbacks(unitCallbackTypeFactory);
		gsonBuilder.registerTypeAdapterFactory(unitCallbackTypeFactory);

		unitGroupCallbackTypeFactory = RuntimeTypeAdapterFactory
				.of(ABUnitGroupCallback.class, "type");
		AbilityBuilderGsonBuilder.registerUnitGroupCallbacks(unitGroupCallbackTypeFactory);
	}
}
