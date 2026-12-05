package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile;

import java.util.concurrent.atomic.AtomicInteger;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.IntMap;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructableEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;

public class CPsuedoProjectileAnon204 implements CDestructableEnumFunction {
	private final CPsuedoProjectile outer;
	private final float collisionRadius;
	private final IntMap<Integer> collisions;
	private final AtomicInteger destCount;
	private final CSimulation game;
	private final int hits;
	private final AbilityPointTarget loc;
	private final int maxHits;
	private final int maxHitsPerTarget;

	public CPsuedoProjectileAnon204(final CPsuedoProjectile outer, final float collisionRadius, final IntMap<Integer> collisions, final AtomicInteger destCount, final CSimulation game, final int hits, final AbilityPointTarget loc, final int maxHits, final int maxHitsPerTarget) {
		this.outer = outer;
		this.collisionRadius = collisionRadius;
		this.collisions = collisions;
		this.destCount = destCount;
		this.game = game;
		this.hits = hits;
		this.loc = loc;
		this.maxHits = maxHits;
		this.maxHitsPerTarget = maxHitsPerTarget;
	}

	@Override
	public boolean call(CDestructable enumDestructable) {
						if (this.hits < this.maxHits && this.collisions.get(enumDestructable.getHandleId(), 0) < this.maxHitsPerTarget
								&& enumDestructable.distance(this.loc.getX(), this.loc.getY()) < this.collisionRadius && this.outer.canHitTarget(this.game, enumDestructable)) {
							destCount.incrementAndGet();
						}
						return false;
						}
}
