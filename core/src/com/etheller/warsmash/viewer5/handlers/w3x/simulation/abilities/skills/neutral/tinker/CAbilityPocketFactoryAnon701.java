package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.tinker;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitClassification;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityRally;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityPointTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffTimedLife;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbstractCAbilityTypeDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CAbilityProjectileListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CProjectile;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;

public class CAbilityPocketFactoryAnon701 implements CAbilityProjectileListener {
	private final CAbilityPocketFactory outer;
	private final CUnit caster;
	private final War3ID factoryUnitBuffId;
	private final float leashRange;
	private final CSimulation simulation;
	private final float spawnInterval;
	private final War3ID spawnUnitBuffId;
	private final float spawnUnitDuration;
	private final War3ID spawnUnitId;
	private final float spawnUnitOffset;

	public CAbilityPocketFactoryAnon701(final CAbilityPocketFactory outer, final CUnit caster, final War3ID factoryUnitBuffId, final float leashRange, final CSimulation simulation, final float spawnInterval, final War3ID spawnUnitBuffId, final float spawnUnitDuration, final War3ID spawnUnitId, final float spawnUnitOffset) {
		this.outer = outer;
		this.caster = caster;
		this.factoryUnitBuffId = factoryUnitBuffId;
		this.leashRange = leashRange;
		this.simulation = simulation;
		this.spawnInterval = spawnInterval;
		this.spawnUnitBuffId = spawnUnitBuffId;
		this.spawnUnitDuration = spawnUnitDuration;
		this.spawnUnitId = spawnUnitId;
		this.spawnUnitOffset = spawnUnitOffset;
	}

					@Override
					public void onLaunch(final CSimulation game, CProjectile projectile, final AbilityTarget target) {

					}

					@Override
					public void onHit(final CSimulation game, CProjectile projectile, final AbilityTarget target) {
						final CUnit factoryUnit = simulation.createUnitSimple(this.outer.factoryUnitId,
								this.caster.getPlayerIndex(), target.getX(), target.getY(),
								game.getGameplayConstants().getBuildingAngle());
						factoryUnit.addClassification(CUnitClassification.SUMMONED);
						factoryUnit.add(game, new CBuffTimedLife(game.getHandleIdAllocator().createId(),
								this.factoryUnitBuffId, this.outer.getDuration(), false));
						final CAbilityFactory factory = new CAbilityFactory(game.getHandleIdAllocator().createId(),
								War3ID.fromString("ANfy"), War3ID.fromString("ANfy"));
						factory.setLeashRange(this.leashRange);
						factory.setSpawnUnitId(this.spawnUnitId);
						factory.setSpawnInterval(this.spawnInterval);
						factory.setBuffId(this.spawnUnitBuffId);
						factory.setDuration(this.spawnUnitDuration);
						factory.setAreaOfEffect(this.spawnUnitOffset);
						factory.setIconShowing(false);
						factoryUnit.add(game, factory);

						factoryUnit.add(game, new CAbilityRally(game.getHandleIdAllocator().createId()));
					}
				}
