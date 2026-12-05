package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.orc.farseer;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.orc.farseer.CAbilityChainLightning.*;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.CAbilityTargetSpellBase;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbilityFields;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.definitions.impl.AbstractCAbilityTypeDefinition;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CTargetType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.projectile.CEffect;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CDamageType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CEffectType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CWeaponSoundTypeJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.SimulationRenderComponentLightning;

	public  final class CEffectChainLightningBolt implements CEffect {

		final int boltLifetimeEndTick;
		final float remainingDamage;
		final float remainingDamageJumpMultiplier;
		final CUnit caster;
		final CUnit targetUnit;
		final SimulationRenderComponentLightning boltFx;
		final War3ID abilityId;
		final War3ID jumpLightningId;
		final EnumSet<CTargetType> jumpTargetsAllowed;
		final float jumpRadius;
		final int remainingJumps;
		int jumpDelayEndTick;

		final Set<CUnit> previousTargets;

		public CEffectChainLightningBolt(final int boltLifetimeEndTick, final int jumpDelayEndTick,
				final float remainingDamage, final float remainingDamageJumpMultiplier, final CUnit caster,
				final CUnit targetUnit, final SimulationRenderComponentLightning boltFx, final War3ID abilityId,
				final War3ID jumpLightningId, final EnumSet<CTargetType> jumpTargetsAllowed, final float jumpRadius,
				final int remainingJumps, final Set<CUnit> previousTargets) {
			this.boltLifetimeEndTick = boltLifetimeEndTick;
			this.jumpDelayEndTick = jumpDelayEndTick;
			this.remainingDamage = remainingDamage;
			this.remainingDamageJumpMultiplier = remainingDamageJumpMultiplier;
			this.caster = caster;
			this.targetUnit = targetUnit;
			this.boltFx = boltFx;
			this.abilityId = abilityId;
			this.jumpLightningId = jumpLightningId;
			this.jumpTargetsAllowed = jumpTargetsAllowed;
			this.jumpRadius = jumpRadius;
			this.remainingJumps = remainingJumps;
			this.previousTargets = previousTargets;
		}

		@Override
		public boolean update(final CSimulation game) {
			final int gameTurnTick = game.getGameTurnTick();
			if ((gameTurnTick >= jumpDelayEndTick) && (remainingJumps > 0)) {
				final List<CUnit> possibleJumpTargets = new ArrayList<>();
				game.getWorldCollision().enumUnitsInRange(targetUnit.getX(), targetUnit.getY(), jumpRadius,
						new CAbilityChainLightningJumpTargetFinder(game, caster, jumpTargetsAllowed, previousTargets, possibleJumpTargets));
				if (!possibleJumpTargets.isEmpty()) {
					final CUnit nextJumpTarget = possibleJumpTargets
							.get(game.getSeededRandom().nextInt(possibleJumpTargets.size()));

					final SimulationRenderComponentLightning lightning = game.createLightning(targetUnit,
							jumpLightningId, nextJumpTarget);
					game.createTemporarySpellEffectOnUnit(nextJumpTarget, abilityId, CEffectType.TARGET);
					final int jumpDelayEndTick = gameTurnTick
							+ (int) StrictMath.ceil(SECONDS_BETWEEN_JUMPS / WarsmashConstants.SIMULATION_STEP_TIME);
					final int boltLifetimeEndTick = gameTurnTick
							+ (int) StrictMath.ceil(BOLT_LIFETIME_SECONDS / WarsmashConstants.SIMULATION_STEP_TIME);
					nextJumpTarget.damage(game, caster, false, true, CAttackType.SPELLS, CDamageType.LIGHTNING,
							CWeaponSoundTypeJass.WHOKNOWS.name(), remainingDamage);
					previousTargets.add(nextJumpTarget);
					game.registerEffect(new CEffectChainLightningBolt(boltLifetimeEndTick, jumpDelayEndTick,
							remainingDamage * remainingDamageJumpMultiplier, remainingDamageJumpMultiplier, caster,
							nextJumpTarget, lightning, abilityId, jumpLightningId, jumpTargetsAllowed, jumpRadius,
							remainingJumps - 1, previousTargets));
				}
				this.jumpDelayEndTick = Integer.MAX_VALUE;
			}
			final boolean done = gameTurnTick >= boltLifetimeEndTick;
			if (done) {
				boltFx.remove();
			}
			return done;
		}
	}
