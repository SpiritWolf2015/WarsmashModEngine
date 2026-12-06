package com.etheller.warsmash.viewer5.handlers.w3x.rendersim;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingType;
import java.util.EnumSet;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Vector3;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.util.RenderMathUtils;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxComplexInstance;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxModel;
import com.etheller.warsmash.viewer5.handlers.mdx.Sequence;
import com.etheller.warsmash.viewer5.handlers.w3x.AnimationTokens;
import com.etheller.warsmash.viewer5.handlers.w3x.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SecondaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SequenceUtils;
import com.etheller.warsmash.viewer5.handlers.w3x.SplatMover;
import com.etheller.warsmash.viewer5.handlers.w3x.UnitSoundset;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.BuildingShadow;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.MovementType;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.AbilityDataUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.commandbuttons.CommandButtonListener;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.commandbuttons.CommandCardPopulatingAbilityVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.AbilityGenericSingleIconPassiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CRarityControl;

public class RenderUnitUpdateAnimationsPart1 {
	public boolean swimming;
	public boolean colorNeedsUpdate;
	public boolean working;
	public boolean invisible;
	public War3MapViewer map;
	public float groundHeight;
	public MdxComplexInstance currentWalkableUnder;
	public MovementType movementType;
	public float dy;
	public Quaternion tempQuat;
	public float deltaTime;
	public float dx;
	public boolean standingOnWater;
	public final RenderUnit outer;
	public RenderUnitUpdateAnimationsPart1(final RenderUnit outer, final boolean swimming, final boolean colorNeedsUpdate, final boolean working, final boolean invisible, final War3MapViewer map, final float groundHeight) {
		this.outer = outer;
		this.currentWalkableUnder = currentWalkableUnder;
		this.movementType = movementType;
		this.dy = dy;
		this.tempQuat = tempQuat;
		this.deltaTime = deltaTime;
		this.dx = dx;
		this.standingOnWater = standingOnWater;

		this.swimming = swimming;
		this.colorNeedsUpdate = colorNeedsUpdate;
		this.working = working;
		this.invisible = invisible;
		this.map = map;
		this.groundHeight = groundHeight;

	}

	public void run() {

		if (invisible && !this.outer.invisible) {
			// turn invisible instantly
			colorNeedsUpdate = true;
		}
		else if (!invisible && this.outer.invisible) {
			// show instantly
			colorNeedsUpdate = true;
		}
		else if ((this.outer.simulationUnit.getFadeTimer() != null) && this.outer.simulationUnit.getFadeTimer().isRunning()) {
			colorNeedsUpdate = true;
		}
		this.outer.invisible = invisible;
		this.outer.swimming = swimming;
		this.outer.working = working;
		if (colorNeedsUpdate) {
			this.outer.updateColor(map);
		}
		final boolean dead = this.outer.simulationUnit.isDead();
		final boolean corpse = this.outer.simulationUnit.isCorpse();
		final boolean boneCorpse = this.outer.simulationUnit.isBoneCorpse();
		final boolean building = this.outer.simulationUnit.isBuilding();
		if (dead) {
			if (!this.outer.dead) {
				this.outer.unitAnimationListenerImpl.playAnimation(true, PrimaryTag.DEATH, SequenceUtils.EMPTY, 1.0f, true);
				this.outer.removeSplats(map);
			}
		}
		else if (building != this.outer.building) {
			if (building) {
				if (this.outer.shadow != null) {
					this.outer.shadow.hide();
				}
				this.outer.createBuildingDecalSplats(map);
			}
			else {
				if (this.outer.shadow != null) {
					this.outer.shadow.show(map.terrain.centerOffset);
				}
				this.outer.removeBuildingDecalSplats(map);
			}
			this.outer.building = building;
		}
		if (boneCorpse && !this.outer.boneCorpse) {
			if (this.outer.simulationUnit.getUnitType().isHero()) {
				this.outer.unitAnimationListenerImpl.playAnimationWithDuration(true, PrimaryTag.DISSIPATE,
						SequenceUtils.EMPTY, this.outer.simulationUnit.getEndingDecayTime(map.simulation), true);
			}
			else {
				this.outer.unitAnimationListenerImpl.playAnimationWithDuration(true, PrimaryTag.DECAY, SequenceUtils.BONE,
						this.outer.simulationUnit.getEndingDecayTime(map.simulation), true);
			}
		}
		else if (corpse && !this.outer.corpse) {
			this.outer.unitAnimationListenerImpl.playAnimationWithDuration(true, PrimaryTag.DECAY, SequenceUtils.FLESH,
					map.simulation.getGameplayConstants().getDecayTime(), true);
		}
		this.outer.dead = dead;
		this.outer.corpse = corpse;
		this.outer.boneCorpse = boneCorpse;
		this.outer.location[2] = this.outer.simulationUnit.getFlyHeight() + groundHeight;
		final float selectionCircleHeight = this.outer.selectionHeight + groundHeight;
		this.outer.instance.moveTo(this.outer.location);
		float simulationFacing = this.outer.simulationUnit.getFacing();
		if (simulationFacing < 0) {
			simulationFacing += 360;
		}
		float renderFacing = this.outer.facing;
		if (renderFacing < 0) {
			renderFacing += 360;
		}
		float facingDelta = simulationFacing - renderFacing;
		if (facingDelta < -180) {
			facingDelta = 360 + facingDelta;
		}
		if (facingDelta > 180) {
			facingDelta = -360 + facingDelta;
		}
		final float absoluteFacingDelta = Math.abs(facingDelta);
		final float turningSign = Math.signum(facingDelta);

		final float absoluteFacingDeltaRadians = (float) Math.toRadians(absoluteFacingDelta);
		float acceleration;
		final boolean endPhase = (absoluteFacingDeltaRadians <= this.outer.orientationInterpolation.getEndingAccelCutoff())
				&& ((this.outer.currentTurnVelocity * turningSign) > 0);
		if (endPhase) {
			this.outer.currentTurnVelocity = (1
					- ((this.outer.orientationInterpolation.getEndingAccelCutoff() - absoluteFacingDeltaRadians)
							/ this.outer.orientationInterpolation.getEndingAccelCutoff()))
					* (this.outer.orientationInterpolation.getMaxVelocity()) * turningSign;
		}
		else {
			acceleration = this.outer.orientationInterpolation.getStartingAcceleration() * turningSign;
			this.outer.currentTurnVelocity = this.outer.currentTurnVelocity + acceleration;
		}
		if ((this.outer.currentTurnVelocity * turningSign) > this.outer.orientationInterpolation.getMaxVelocity()) {
			this.outer.currentTurnVelocity = this.outer.orientationInterpolation.getMaxVelocity() * turningSign;
		}
		float angleToAdd = (float) ((Math.toDegrees(this.outer.currentTurnVelocity) * deltaTime) / 0.03f);

		if (absoluteFacingDelta < Math.abs(angleToAdd)) {
			angleToAdd = facingDelta;
			this.outer.currentTurnVelocity = 0.0f;
		}
		this.outer.facing = (((this.outer.facing + angleToAdd) % 360) + 360) % 360;
		this.outer.instance.setLocalRotation(tempQuat.setFromAxis(RenderMathUtils.VEC3_UNIT_Z, this.outer.facing));

		final float facingRadians = (float) Math.toRadians(this.outer.facing);
		final float maxPitch = (float) Math.toRadians(this.outer.typeData.getMaxPitch());
		final float maxRoll = (float) Math.toRadians(this.outer.typeData.getMaxRoll());
		final float sampleRadius = this.outer.typeData.getElevationSampleRadius();
		float pitch, roll;
		final float pitchSampleForwardX = this.outer.location[0] + (sampleRadius * (float) Math.cos(facingRadians));
		final float pitchSampleForwardY = this.outer.location[1] + (sampleRadius * (float) Math.sin(facingRadians));
		final float pitchSampleBackwardX = this.outer.location[0] - (sampleRadius * (float) Math.cos(facingRadians));
		final float pitchSampleBackwardY = this.outer.location[1] - (sampleRadius * (float) Math.sin(facingRadians));
		final double leftOfFacingAngle = facingRadians + (Math.PI / 2);
		final float rollSampleForwardX = this.outer.location[0] + (sampleRadius * (float) Math.cos(leftOfFacingAngle));
		final float rollSampleForwardY = this.outer.location[1] + (sampleRadius * (float) Math.sin(leftOfFacingAngle));
		final float rollSampleBackwardX = this.outer.location[0] - (sampleRadius * (float) Math.cos(leftOfFacingAngle));
		final float rollSampleBackwardY = this.outer.location[1] - (sampleRadius * (float) Math.sin(leftOfFacingAngle));
		final float pitchSampleGroundHeight1;
		final float pitchSampleGroundHeight2;
		final float rollSampleGroundHeight1;
		final float rollSampleGroundHeight2;
		if (currentWalkableUnder != null) {
			pitchSampleGroundHeight1 = this.outer.getGroundHeightSample(groundHeight, currentWalkableUnder, pitchSampleBackwardX,
					pitchSampleBackwardY);
			pitchSampleGroundHeight2 = this.outer.getGroundHeightSample(groundHeight, currentWalkableUnder, pitchSampleForwardX,
					pitchSampleForwardY);
			rollSampleGroundHeight1 = this.outer.getGroundHeightSample(groundHeight, currentWalkableUnder, rollSampleBackwardX,
					rollSampleBackwardY);
			rollSampleGroundHeight2 = this.outer.getGroundHeightSample(groundHeight, currentWalkableUnder, rollSampleForwardX,
					rollSampleForwardY);
		}
		else {
			final float pitchGroundHeight1 = map.terrain.getGroundHeight(pitchSampleBackwardX, pitchSampleBackwardY);
			final float pitchGroundHeight2 = map.terrain.getGroundHeight(pitchSampleForwardX, pitchSampleForwardY);
			final float rollGroundHeight1 = map.terrain.getGroundHeight(rollSampleBackwardX, rollSampleBackwardY);
			final float rollGroundHeight2 = map.terrain.getGroundHeight(rollSampleForwardX, rollSampleForwardY);
			if (standingOnWater) {
				pitchSampleGroundHeight1 = Math.max(pitchGroundHeight1,
						map.terrain.getWaterHeight(pitchSampleBackwardX, pitchSampleBackwardY));
				pitchSampleGroundHeight2 = Math.max(pitchGroundHeight2,
						map.terrain.getWaterHeight(pitchSampleForwardX, pitchSampleForwardY));
				rollSampleGroundHeight1 = Math.max(rollGroundHeight1,
						map.terrain.getWaterHeight(rollSampleBackwardX, rollSampleBackwardY));
				rollSampleGroundHeight2 = Math.max(rollGroundHeight2,
						map.terrain.getWaterHeight(rollSampleForwardX, rollSampleForwardY));
			}
			else {
				pitchSampleGroundHeight1 = pitchGroundHeight1;
				pitchSampleGroundHeight2 = pitchGroundHeight2;
				rollSampleGroundHeight1 = rollGroundHeight1;
				rollSampleGroundHeight2 = rollGroundHeight2;
			}
		}
		pitch = Math.max(-maxPitch, Math.min(maxPitch,
				(float) Math.atan2(pitchSampleGroundHeight2 - pitchSampleGroundHeight1, sampleRadius * 2)));
		roll = Math.max(-maxRoll, Math.min(maxRoll,
				(float) Math.atan2(rollSampleGroundHeight2 - rollSampleGroundHeight1, sampleRadius * 2)));
		this.outer.instance.rotate(tempQuat.setFromAxisRad(RenderMathUtils.VEC3_UNIT_Y, -pitch));
		this.outer.instance.rotate(tempQuat.setFromAxisRad(RenderMathUtils.VEC3_UNIT_X, roll));

		map.worldScene.instanceMoved(this.outer.instance, this.outer.location[0], this.outer.location[1]);
		if (this.outer.shadow != null) {
			this.outer.shadow.move(dx, dy, map.terrain.centerOffset);
			this.outer.shadow.setHeightAbsolute(currentWalkableUnder != null, groundHeight + map.imageWalkableZOffset);
		}
		if (this.outer.selectionCircle != null) {
			this.outer.selectionCircle.move(dx, dy, map.terrain.centerOffset);
			this.outer.selectionCircle.setHeightAbsolute(
					(currentWalkableUnder != null)
							|| ((movementType == MovementType.FLY) || (movementType == MovementType.HOVER)),
					selectionCircleHeight + map.imageWalkableZOffset);
		}
		if (this.outer.selectionPreviewHighlight != null) {
			this.outer.selectionPreviewHighlight.move(dx, dy, map.terrain.centerOffset);
			this.outer.selectionPreviewHighlight.setHeightAbsolute(
					(currentWalkableUnder != null)
							|| ((movementType == MovementType.FLY) || (movementType == MovementType.HOVER)),
					selectionCircleHeight + map.imageWalkableZOffset);
		}
		this.outer.unitAnimationListenerImpl.update();
	}
}
