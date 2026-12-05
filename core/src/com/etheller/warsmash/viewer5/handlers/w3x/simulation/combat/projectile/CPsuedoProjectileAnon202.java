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

public class CPsuedoProjectileAnon202 implements CDestructableEnumFunction {
	private final CPsuedoProjectile outer;
	private final float collisionRadius;
	private final IntMap<Integer> collisions;
	private final CSimulation game;
	private int hits;
	private final AbilityPointTarget loc;
	private final int maxHits;
	private final int maxHitsPerTarget;

	public CPsuedoProjectileAnon202(final CPsuedoProjectile outer, final float collisionRadius, final IntMap<Integer> collisions, final CSimulation game, final int hits, final AbilityPointTarget loc, final int maxHits, final int maxHitsPerTarget) {
		this.outer = outer;
		this.collisionRadius = collisionRadius;
		this.collisions = collisions;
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
						this.outer.onHitTarget(this.game, enumDestructable);
						if (this.maxHits > 0) {
							this.hits++;
						}
						this.collisions.put(enumDestructable.getHandleId(), this.collisions.get(enumDestructable.getHandleId(), 0) + 1);
					}
					return false;
					}
}
