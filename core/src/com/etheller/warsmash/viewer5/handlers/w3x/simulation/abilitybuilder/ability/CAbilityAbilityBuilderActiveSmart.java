package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SecondaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityCategory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.autocast.AutocastType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.AbstractGenericSingleIconActiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.CBehaviorAbilityBuilderBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABAction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderConfiguration;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.impl.CAbilityTypeAbilityBuilderLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors.CBehavior;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.AbilityTargetCheckReceiver;

// 待办：弄清是否需要 smart？尚未实现
@Deprecated
public class CAbilityAbilityBuilderActiveSmart extends AbstractGenericSingleIconActiveAbility implements AbilityBuilderActiveAbility {

	List<CAbilityTypeAbilityBuilderLevelData> levelData;
	private AbilityBuilderConfiguration config;
	private Map<String, Object> localStore;
	private CBehaviorAbilityBuilderBase behavior;
	
	private int castId = 0;

	public CAbilityAbilityBuilderActiveSmart(int handleId, War3ID code, War3ID alias, List<CAbilityTypeAbilityBuilderLevelData> levelData, AbilityBuilderConfiguration config, Map<String, Object> localStore) {
		super(handleId, code, alias);
		this.levelData = levelData;
		this.config = config;
		this.localStore = localStore;
	}
	
	@Override
	public void setLevel(CSimulation game, CUnit unit, int level) {
		super.setLevel(game, unit, level);
		localStore.put(ABLocalStoreKeys.CURRENTLEVEL, level);
	}

	@Override
	public void onAdd(CSimulation game, CUnit unit) {
		this.behavior = new CBehaviorAbilityBuilderBase(unit, localStore, this);
		if (config.getOnAddAbility() != null) {
			for (ABAction action : config.getOnAddAbility()) {
				action.runAction(game, unit, localStore, castId);
			}
		}
	}

	@Override
	public void onRemove(CSimulation game, CUnit unit) {
		if (config.getOnRemoveAbility() != null) {
			for (ABAction action : config.getOnRemoveAbility()) {
				action.runAction(game, unit, localStore, castId);
			}
		}
	}

	@Override
	public void onTick(CSimulation game, CUnit unit) {
	}

	@Override
	public void onDeath(CSimulation game, CUnit unit) {
		if (config.getOnDeathPreCast() != null) {
			for (ABAction action : config.getOnDeathPreCast()) {
				action.runAction(game, unit, localStore, castId);
			}
		}
	}

	@Override
	public void onCancelFromQueue(CSimulation game, CUnit unit, int orderId) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public CBehavior begin(CSimulation game, CUnit caster, int orderId, CWidget target) {
		this.castId++;
		return this.behavior.reset();
	}

	@Override
	public CBehavior begin(CSimulation game, CUnit caster, int orderId, AbilityPointTarget point) {
		// 待办：自动生成的方法存根
		return null;
	}

	@Override
	public CBehavior beginNoTarget(CSimulation game, CUnit caster, int orderId) {
		// 待办：自动生成的方法存根
		return null;
	}

	@Override
	protected void innerCheckCanTarget(CSimulation game, CUnit unit, int orderId, CWidget target,
			AbilityTargetCheckReceiver<CWidget> receiver) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	protected void innerCheckCanSmartTarget(CSimulation game, CUnit unit, int orderId, CWidget target,
			AbilityTargetCheckReceiver<CWidget> receiver) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	protected void innerCheckCanTarget(CSimulation game, CUnit unit, int orderId, AbilityPointTarget target,
			AbilityTargetCheckReceiver<AbilityPointTarget> receiver) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	protected void innerCheckCanSmartTarget(CSimulation game, CUnit unit, int orderId, AbilityPointTarget target,
			AbilityTargetCheckReceiver<AbilityPointTarget> receiver) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	protected void innerCheckCanTargetNoTarget(CSimulation game, CUnit unit, int orderId,
			AbilityTargetCheckReceiver<Void> receiver) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	protected void innerCheckCanUse(CSimulation game, CUnit unit, int orderId, AbilityActivationReceiver receiver) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public boolean isToggleOn() {
		// 待办：自动生成的方法存根
		return false;
	}

	@Override
	public int getBaseOrderId() {
		// 待办：自动生成的方法存根
		return 0;
	}

	public PrimaryTag getCastingPrimaryTag() {
		return null;
	}

	public EnumSet<SecondaryTag> getCastingSecondaryTags() {
		return null;
	}

	@Override
	public List<CAbilityTypeAbilityBuilderLevelData> getLevelData() {
		return levelData;
	}

	@Override
	public AbilityBuilderConfiguration getConfig() {
		return config;
	}

	@Override
	public Map<String, Object> getLocalStore() {
		return localStore;
	}

	public void startCooldown(CSimulation game, CUnit unit) {
		// 待办：自动生成的方法存根
	}

	@Override
	public int getChargedManaCost() {
		// 待办：自动生成的方法存根
		return 0;
	}

	@Override
	public void activate(CSimulation game, CUnit caster) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public void deactivate(CSimulation game, CUnit caster) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public int getOffOrderId() {
		// 待办：自动生成的方法存根
		return 0;
	}

	@Override
	public boolean isSeparateOnAndOff() {
		// 待办：自动生成的方法存根
		return false;
	}

	@Override
	public void runBeginCastingActions(CSimulation game, CUnit caster, int orderId) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public void runEndCastingActions(CSimulation game, CUnit caster, int orderId) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public void runChannelTickActions(CSimulation game, CUnit caster, int orderId) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public void runEndChannelActions(CSimulation game, CUnit caster, int orderId) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public void runCancelPreCastActions(CSimulation game, CUnit caster, int orderId) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public float getArea() {
		// 待办：自动生成的方法存根
		return 0;
	}

	@Override
	public float getCastRange() {
		// 待办：自动生成的方法存根
		return 0;
	}

	@Override
	public War3ID getOnTooltipOverride() {
		// 待办：自动生成的方法存根
		return null;
	}

	@Override
	public War3ID getOffTooltipOverride() {
		// 待办：自动生成的方法存根
		return null;
	}

	@Override
	public void resetCooldown(CSimulation game, CUnit unit) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public void setCastRange(float castRange) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public void runOnOrderIssuedActions(CSimulation game, CUnit caster, int orderId) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public AutocastType getAutocastType() {
		// 待办：自动生成的方法存根
		return null;
	}

	@Override
	public void checkCanAutoTarget(CSimulation game, CUnit unit, int orderId, CWidget target,
			AbilityTargetCheckReceiver<CWidget> receiver) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public void checkCanAutoTarget(CSimulation game, CUnit unit, int orderId, AbilityPointTarget target,
			AbilityTargetCheckReceiver<AbilityPointTarget> receiver) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public void checkCanAutoTargetNoTarget(CSimulation game, CUnit unit, int orderId,
			AbilityTargetCheckReceiver<Void> receiver) {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public float getCooldown() {
		// 待办：自动生成的方法存根
		return 0;
	}

	@Override
	public void setAutoCastOff() {
		// 待办：自动生成的方法存根
		
	}

	@Override
	public boolean isPhysical() {
		// 待办：自动生成的方法存根
		return false;
	}

	@Override
	public boolean isUniversal() {
		// 待办：自动生成的方法存根
		return false;
	}

	@Override
	public CAbilityCategory getAbilityCategory() {
		// 待办：自动生成的方法存根
		return null;
	}

	@Override
	public float getCooldownRemainingTicks(CSimulation game, CUnit unit) {
		// 待办：自动生成的方法存根
		return 0;
	}

	@Override
	public int getAbilityIntField(String field) {
		// 待办：自动生成的方法存根
		return 0;
	}

}
