package com.etheller.warsmash.viewer5.handlers.w3x.simulation.behaviors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.geom.Point2D;
import java.awt.geom.Point2D.Float;
import java.util.List;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SequenceUtils;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.MovementType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWorldCollision;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.pathing.CPathfindingProcessor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.pathing.GridMapping;

public class CBehaviorMoveUpdatePart1 {
	public CSimulation simulation;
	public float prevX;
	public double goalAngleRad;
	public MovementType movementType;
	public CWorldCollision worldCollision;
	public PathingGrid pathingGrid;
	public float propulsionWindow;
	public float startFloatingX;
	public float absDelta;
	public float deltaY;
	public float delta;
	public float prevY;
	public float startFloatingY;
	public float goalAngle;
	public float facing;
	public boolean blockedByGiveUpUntilTickDelay;
	public float collisionSize;
	public int speed;
	public float deltaX;
	public float currentTargetX;
	public float currentTargetY;
	public final CBehaviorMove outer;
	public CBehaviorMoveUpdatePart1(final CBehaviorMove outer, final CSimulation simulation, final float prevX) {
		this.outer = outer;
		this.simulation = simulation;
		this.prevX = prevX;

	}

	public void run() {

		prevY = this.outer.unit.getY();

		movementType = this.outer.unit.getMovementType();
		if (movementType == null) {
			movementType = MovementType.DISABLED;
		}
		else if ((movementType == MovementType.FOOT) && this.outer.disableCollision) {
			movementType = MovementType.FOOT_NO_COLLISION;
		}
		pathingGrid = simulation.getPathingGrid();
		worldCollision = simulation.getWorldCollision();
		collisionSize = this.outer.unit.getUnitType().getCollisionSize();
		startFloatingX = prevX;
		startFloatingY = prevY;
		if (this.outer.path == null) {
			if (!this.outer.pathfindingActive) {
				if (this.outer.followUnit != null) {
					this.outer.target.x = this.outer.followUnit.getX();
					this.outer.target.y = this.outer.followUnit.getY();
				}
				simulation.findNaiveSlowPath(this.outer.unit, this.outer.followUnit, startFloatingX, startFloatingY, this.outer.target,
						movementType, collisionSize, true, this.outer);
				this.outer.pathfindingActive = true;
				this.outer.firstPathfindJob = true;
			}
		}
		else if ((this.outer.followUnit != null) && (this.outer.path.size() > 1) && (this.outer.target.distance(this.outer.followUnit.getX(),
				this.outer.followUnit.getY()) > (0.1 * this.outer.target.distance(this.outer.unit.getX(), this.outer.unit.getY())))) {
			this.outer.target.x = this.outer.followUnit.getX();
			this.outer.target.y = this.outer.followUnit.getY();
			if (this.outer.pathfindingActive) {
				simulation.removeFromPathfindingQueue(this.outer);
			}
			simulation.findNaiveSlowPath(this.outer.unit, this.outer.followUnit, startFloatingX, startFloatingY, this.outer.target,
					movementType, collisionSize, this.outer.searchCycles < 4, this.outer);
			this.outer.pathfindingActive = true;
		}
		if ((this.outer.path == null) || this.outer.path.isEmpty()) {
			if (this.outer.followUnit != null) {
				currentTargetX = this.outer.followUnit.getX();
				currentTargetY = this.outer.followUnit.getY();
			}
			else {
				currentTargetX = this.outer.target.x;
				currentTargetY = this.outer.target.y;
			}
		}
		else {
			if ((this.outer.followUnit != null) && (this.outer.path.size() == 1)) {
				currentTargetX = this.outer.followUnit.getX();
				currentTargetY = this.outer.followUnit.getY();
			}
			else {
				final Point2D.Float nextPathElement = this.outer.path.get(0);
				currentTargetX = nextPathElement.x;
				currentTargetY = nextPathElement.y;
			}
		}

		deltaX = currentTargetX - prevX;
		deltaY = currentTargetY - prevY;
		goalAngleRad = Math.atan2(deltaY, deltaX);
		goalAngle = (float) Math.toDegrees(goalAngleRad);
		if (goalAngle < 0) {
			goalAngle += 360;
		}
		facing = this.outer.unit.getFacing();
		delta = goalAngle - facing;
		propulsionWindow = this.outer.unit.getPropWindow();
		final float turnRate = this.outer.unit.getTurnRate();
		speed = this.outer.unit.getSpeed();

		if (delta < -180) {
			delta = 360 + delta;
		}
		if (delta > 180) {
			delta = -360 + delta;
		}
		absDelta = Math.abs(delta);

		if ((absDelta <= 1.0) && (absDelta != 0)) {
			this.outer.unit.setFacing(goalAngle);
		}
		else {
			float angleToAdd = Math.signum(delta) * (float) Math.toDegrees(turnRate);
			if (absDelta < Math.abs(angleToAdd)) {
				angleToAdd = delta;
			}
			facing += angleToAdd;
			this.outer.unit.setFacing(facing);
		}
		blockedByGiveUpUntilTickDelay = simulation.getGameTurnTick() < this.outer.giveUpUntilTurnTick;
	}
}
