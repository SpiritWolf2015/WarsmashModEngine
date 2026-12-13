package com.etheller.warsmash.viewer5.handlers.w3x.simulation.util;

import java.awt.image.BufferedImage;

import com.badlogic.gdx.graphics.Color;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.TextTag;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackInstant;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAbilityCollisionProjectileListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAbilityProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAbilityProjectileListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAttackProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CCollisionProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CJassProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CPsuedoProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;

/** 职责：为逻辑层自动玩一局测试提供不触碰渲染后端的空控制器。 */
public class SimulationRenderControllerStub implements SimulationRenderController {
	public CAttackProjectile createAttackProjectile(final CSimulation arg0,
			final float arg1,
			final float arg2,
			final float arg3,
			final CUnit arg4,
			final CUnitAttackMissile arg5,
			final AbilityTarget arg6,
			final float arg7,
			final int arg8,
			final CUnitAttackListener arg9) {
		return null;
	}

	public CAbilityProjectile createProjectile(final CSimulation arg0,
			final float arg1,
			final float arg2,
			final float arg3,
			final float arg4,
			final boolean arg5,
			final CUnit arg6,
			final War3ID arg7,
			final AbilityTarget arg8,
			final CAbilityProjectileListener arg9) {
		return null;
	}

	public CJassProjectile createJassProjectile(final CSimulation arg0,
			final float arg1,
			final float arg2,
			final float arg3,
			final float arg4,
			final boolean arg5,
			final CUnit arg6,
			final War3ID arg7,
			final AbilityTarget arg8) {
		return null;
	}

	public CCollisionProjectile createCollisionProjectile(final CSimulation arg0,
			final float arg1,
			final float arg2,
			final float arg3,
			final float arg4,
			final boolean arg5,
			final CUnit arg6,
			final War3ID arg7,
			final AbilityTarget arg8,
			final int arg9,
			final int arg10,
			final float arg11,
			final float arg12,
			final float arg13,
			final CAbilityCollisionProjectileListener arg14,
			final boolean arg15) {
		return null;
	}

	public CPsuedoProjectile createPseudoProjectile(final CSimulation arg0,
			final float arg1,
			final float arg2,
			final float arg3,
			final float arg4,
			final float arg5,
			final int arg6,
			final boolean arg7,
			final CUnit arg8,
			final War3ID arg9,
			final CEffectType arg10,
			final int arg11,
			final AbilityTarget arg12,
			final int arg13,
			final int arg14,
			final float arg15,
			final float arg16,
			final CAbilityCollisionProjectileListener arg17,
			final boolean arg18) {
		return null;
	}

	public SimulationRenderComponentLightning createLightning(final CSimulation arg0,
			final War3ID arg1,
			final CUnit arg2,
			final CUnit arg3) {
		return null;
	}

	public SimulationRenderComponentLightning createLightning(final CSimulation arg0,
			final War3ID arg1,
			final CUnit arg2,
			final CUnit arg3,
			final Float arg4) {
		return null;
	}

	public SimulationRenderComponentLightning createAbilityLightning(final CSimulation arg0,
			final War3ID arg1,
			final CUnit arg2,
			final CUnit arg3,
			final int arg4) {
		return null;
	}

	public SimulationRenderComponentLightning createAbilityLightning(final CSimulation arg0,
			final War3ID arg1,
			final CUnit arg2,
			final CUnit arg3,
			final int arg4,
			final Float arg5) {
		return null;
	}

	public CUnit createUnit(final CSimulation arg0,
			final War3ID arg1,
			final int arg2,
			final float arg3,
			final float arg4,
			final float arg5) {
		return null;
	}

	public CItem createItem(final CSimulation arg0, final War3ID arg1, final float arg2, final float arg3) {
		return null;
	}

	public CDestructable createDestructable(final War3ID arg0,
			final float arg1,
			final float arg2,
			final float arg3,
			final float arg4,
			final int arg5) {
		return null;
	}

	public CDestructable createDestructableZ(final War3ID arg0,
			final float arg1,
			final float arg2,
			final float arg3,
			final float arg4,
			final float arg5,
			final int arg6) {
		return null;
	}

	public void createInstantAttackEffect(final CSimulation arg0,
			final CUnit arg1,
			final CUnitAttackInstant arg2,
			final CWidget arg3) {
	}

	public void spawnDamageSound(final CWidget arg0, final String arg1, final String arg2) {
	}

	public void spawnUnitConstructionSound(final CUnit arg0, final CUnit arg1) {
	}

	public void removeUnit(final CUnit arg0) {
	}

	public void removeDestructable(final CDestructable arg0) {
	}

	public BufferedImage getBuildingPathingPixelMap(final War3ID arg0) {
		return null;
	}

	public BufferedImage getDestructablePathingPixelMap(final War3ID arg0) {
		return null;
	}

	public BufferedImage getDestructablePathingDeathPixelMap(final War3ID arg0) {
		return null;
	}

	public void spawnUnitConstructionFinishSound(final CUnit arg0) {
	}

	public void spawnUnitUpgradeFinishSound(final CUnit arg0) {
	}

	public void spawnDeathExplodeEffect(final CUnit arg0, final War3ID arg1) {
	}

	public void spawnGainLevelEffect(final CUnit arg0) {
	}

	public void spawnUnitReadySound(final CUnit arg0) {
	}

	public void unitRepositioned(final CUnit arg0) {
	}

	public TextTag spawnTextTag(final CUnit arg0, final TextTagConfigType arg1, final int arg2) {
		return null;
	}

	public TextTag spawnTextTag(final CUnit arg0, final TextTagConfigType arg1, final String arg2) {
		return null;
	}

	public TextTag createTextTag() {
		return null;
	}

	public void destroyTextTag(final TextTag arg0) {
	}

	public void spawnEffectOnUnit(final CUnit arg0, final String arg1) {
	}

	public void spawnTemporarySpellEffectOnUnit(final CUnit arg0, final War3ID arg1, final CEffectType arg2) {
	}

	public SimulationRenderComponentModel spawnPersistentSpellEffectOnUnit(final CUnit arg0,
			final War3ID arg1,
			final CEffectType arg2) {
		return null;
	}

	public SimulationRenderComponentModel spawnPersistentSpellEffectOnUnit(final CUnit arg0,
			final War3ID arg1,
			final CEffectType arg2,
			final int arg3) {
		return null;
	}

	public SimulationRenderComponentModel spawnSpellEffectOnPoint(final float arg0,
			final float arg1,
			final float arg2,
			final War3ID arg3,
			final CEffectType arg4,
			final int arg5) {
		return null;
	}

	public void spawnTemporarySpellEffectOnPoint(final float arg0,
			final float arg1,
			final float arg2,
			final War3ID arg3,
			final CEffectType arg4,
			final int arg5) {
	}

	public void spawnUIUnitGetItemSound(final CUnit arg0, final CItem arg1) {
	}

	public void spawnUIUnitDropItemSound(final CUnit arg0, final CItem arg1) {
	}

	public SimulationRenderComponent spawnAbilitySoundEffect(final CUnit arg0, final War3ID arg1) {
		return null;
	}

	public SimulationRenderComponent loopAbilitySoundEffect(final CUnit arg0, final War3ID arg1) {
		return null;
	}

	public void stopAbilitySoundEffect(final CUnit arg0, final War3ID arg1) {
	}

	public void unitPreferredSelectionReplacement(final CUnit arg0, final CUnit arg1) {
	}

	public void heroRevived(final CUnit arg0) {
	}

	public void heroDeathEvent(final CUnit arg0) {
	}

	public SimulationRenderComponentModel createSpellEffectOverDestructable(final CUnit arg0,
			final CDestructable arg1,
			final War3ID arg2,
			final float arg3) {
		return null;
	}

	public void unitUpgradingEvent(final CUnit arg0, final War3ID arg1) {
	}

	public void unitCancelUpgradingEvent(final CUnit arg0, final War3ID arg1) {
	}

	public void setBlight(final float arg0, final float arg1, final float arg2, final boolean arg3) {
	}

	public void unitUpdatedType(final CUnit arg0, final War3ID arg1) {
	}

	public void changeUnitColor(final CUnit arg0, final int arg1) {
	}

	public void changeUnitPlayerColor(final CUnit arg0, final int arg1, final int arg2) {
	}

	public void changeUnitVertexColor(final CUnit arg0, final Color arg1) {
	}

	public void changeUnitVertexColor(final CUnit arg0, final float arg1, final float arg2, final float arg3) {
	}

	public void changeUnitVertexColor(final CUnit arg0,
			final float arg1,
			final float arg2,
			final float arg3,
			final float arg4) {
	}

	public float[] getUnitVertexColor(final CUnit arg0) {
		return null;
	}

	public int getTerrainHeight(final float arg0, final float arg1) {
		return 0;
	}

	public boolean isTerrainRomp(final float arg0, final float arg1) {
		return false;
	}

	public boolean isTerrainWater(final float arg0, final float arg1) {
		return false;
	}
}
