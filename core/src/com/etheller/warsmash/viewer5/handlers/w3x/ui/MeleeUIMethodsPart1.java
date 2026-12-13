package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.UnitSound;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.AbstractCAbilityBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityRally;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CWidgetAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ExternStringMsgTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.ClickableFrame;

public class MeleeUIMethodsPart1 {
	public Vector2 screenCoordsVector;
	public AbilityPointTarget clickLocationTemp2;
	public Vector3 clickLocationTemp;
	public final MeleeUI outer;
	public MeleeUIMethodsPart1(final MeleeUI outer, final Vector2 screenCoordsVector,
			final AbilityPointTarget clickLocationTemp2, final Vector3 clickLocationTemp) {
		this.outer = outer;
		this.screenCoordsVector = screenCoordsVector;
		this.clickLocationTemp2 = clickLocationTemp2;
		this.clickLocationTemp = clickLocationTemp;

	}

	public boolean run(final int screenX, final int screenY, final float worldScreenY, final int button) {

		if (!this.outer.userControlEnabled) {
			return false;
		}
		this.outer.allowDrag = false;
		if (button == Input.Buttons.FORWARD) {
			if (this.outer.selectedUnits.size() > 1) {
				this.outer.advanceSelectedSubGroup();new MeleeUITouchDownPart10(this.outer).run();
			}
			return false;
		} else if (button == Input.Buttons.BACK) {
			if (this.outer.selectedUnits.size() > 1) {
				this.outer.advanceSelectedSubGroupReverse();new MeleeUITouchDownPart11(this.outer).run();
			}
			return false;
		}
		screenCoordsVector.set(screenX, screenY);new MeleeUITouchDownPart14(this.outer, screenCoordsVector).run();
		if (this.outer.meleeUIMinimap.containsMouse(screenCoordsVector.x, screenCoordsVector.y)) {
			final Vector2 worldPoint = this.outer.meleeUIMinimap.getWorldPointFromScreen(screenCoordsVector.x,
					screenCoordsVector.y);new MeleeUITouchDownPart12(this.outer, worldPoint).run();
			return true;
		}
		final UIFrame clickedUIFrame = this.outer.rootFrame.touchDown(screenCoordsVector.x, screenCoordsVector.y, button);
		if (clickedUIFrame == null) {
			// 尝试与世界交互
			if (this.outer.activeCommand != null) {
				if (button == Input.Buttons.RIGHT) {
					this.outer.activeCommandUnit = null;new MeleeUITouchDownPart4(this.outer).run();
				} else if (button == Input.Buttons.LEFT) {
					final boolean shiftDown = this.outer.isShiftDown();
					final MeleeUITouchDownPart8 _s45h = new MeleeUITouchDownPart8(this.outer, screenX, worldScreenY);
_s45h.run();
RenderWidget rayPickUnit = _s45h.rayPickUnit;
					if (rayPickUnit != null) {
						this.outer.useActiveCommandOnUnit(shiftDown, rayPickUnit);
					} else {
						this.outer.war3MapViewer.getClickLocation(clickLocationTemp, screenX, (int) worldScreenY,
								this.outer.activeCommandUnit.getSimulationUnit().isMovementOnWaterAllowed(), true);new MeleeUITouchDownPart15(this.outer, clickLocationTemp2, clickLocationTemp).run();

						if (this.outer.draggingItem != null) {
							this.outer.war3MapViewer.showConfirmation(clickLocationTemp, 0, 1, 0);new MeleeUITouchDownPart2(this.outer, shiftDown, clickLocationTemp2).run();
						} else {
							final ExternStringMsgTargetCheckReceiver<AbilityPointTarget> pointTargetReceiver =
									ExternStringMsgTargetCheckReceiver.getInstance();
							final MeleeUITouchDownPart5 _s45hA = new MeleeUITouchDownPart5(this.outer,
									clickLocationTemp2, pointTargetReceiver);
_s45hA.run();
Vector2 target = _s45hA.target;
							if (target != null) {
								if ((this.outer.activeCommand instanceof CAbilityAttack)
										&& (this.outer.activeCommandOrderId == OrderIds.attack)) {
									this.outer.war3MapViewer.showConfirmation(clickLocationTemp, 1, 0, 0);
								} else {
									this.outer.war3MapViewer.showConfirmation(clickLocationTemp, 0, 1, 0);
								}
								this.outer.unitOrderListener.issuePointOrder(
										this.outer.activeCommandUnit.getSimulationUnit().getHandleId(),
										this.outer.activeCommand.getHandleId(), this.outer.activeCommandOrderId,
										clickLocationTemp2.x, clickLocationTemp2.y, shiftDown);
								final MeleeUITouchDownPart1 _s45hB = new MeleeUITouchDownPart1(this.outer,
										clickLocationTemp2, shiftDown);
_s45hB.run();
AbilityTarget targetToUse = _s45hB.targetToUse;
								if (this.outer.activeCommand instanceof AbstractCAbilityBuild) {
									this.outer.war3MapViewer.getUiSounds().getSound("PlaceBuildingDefault")
											.play(this.outer.uiScene.audioContext, 0, 0, 0);
								} else if (this.outer.activeCommand instanceof CAbilityRally) {
									this.outer.war3MapViewer.getUiSounds().getSound("RallyPointPlace")
											.play(this.outer.uiScene.audioContext, 0, 0, 0);
								}
								if (!shiftDown) {
									this.outer.subMenuOrderIdStack.clear();new MeleeUITouchDownPart6(this.outer).run();
								}

							} else {
								if ((this.outer.activeCommandUnitTargetFilter.lastFailureMessage != null)
										&& !this.outer.activeCommandUnitTargetFilter.lastFailureMessage.isEmpty()) {
									this.outer.showInterfaceError(this.outer.activeCommandUnit.getSimulationUnit().getPlayerIndex(),
											this.outer.activeCommandUnitTargetFilter.lastFailureMessage);
								} else {
									final String externStringKey = pointTargetReceiver.getExternStringKey();
									if ((externStringKey != null) && !externStringKey.isEmpty()) {
										this.outer.showInterfaceError(this.outer.activeCommandUnit.getSimulationUnit().getPlayerIndex(),
												externStringKey);
									} else {
										this.outer.showInterfaceError(this.outer.activeCommandUnit.getSimulationUnit().getPlayerIndex(),
												CommandStringErrorKeys.MUST_TARGET_A_UNIT_WITH_THIS_ACTION);
									}
								}
							}
						}

					}
				}
			} else {
				if (button == Input.Buttons.RIGHT) {
					if ((this.outer.getSelectedUnit() != null) && (this.outer.getSelectedUnit().getSimulationUnit()
							.getPlayerIndex() == this.outer.war3MapViewer.getLocalPlayerIndex())) {
						RenderWidget rayPickUnit = this.outer.war3MapViewer.rayPickUnit(screenX, worldScreenY,
								this.outer.anyClickableUnitFilter);
						if (rayPickUnit == null) {
							rayPickUnit = this.outer.war3MapViewer.rayPickUnit(screenX, worldScreenY,
									this.outer.anyTargetableUnitFilter);
						}
						if (rayPickUnit != null) {
							boolean ordered = false;final MeleeUITouchDownPart13 _s45hA = new MeleeUITouchDownPart13(this.outer);
_s45hA.run();
boolean rallied = _s45hA.rallied;
boolean attacked = _s45hA.attacked;
							for (final RenderUnit unit : this.outer.selectedUnits) {
								CAbility abilityToUse = null;final MeleeUITouchDownPart16 _s45p1 = new MeleeUITouchDownPart16(this.outer);
_s45p1.run();
CWidget targetToUse = _s45p1.targetToUse;
								for (final CAbility ability : unit.getSimulationUnit().getAbilities()) {
									ability.checkCanTarget(this.outer.war3MapViewer.simulation, unit.getSimulationUnit(),
											OrderIds.smart, rayPickUnit.getSimulationWidget(),
											CWidgetAbilityTargetCheckReceiver.INSTANCE);final MeleeUITouchDownPart17 _s45hC = new MeleeUITouchDownPart17(this.outer);
_s45hC.run();
CWidget targetWidget = _s45hC.targetWidget;
									if (targetWidget != null) {
										abilityToUse = ability;
										targetToUse = targetWidget;
										new MeleeUITouchDownPart18(this.outer, targetToUse, targetWidget).run();
									}
								}
								if (abilityToUse != null) {
									this.outer.unitOrderListener.issueTargetOrder(unit.getSimulationUnit().getHandleId(),
											abilityToUse.getHandleId(), OrderIds.smart, targetToUse.getHandleId(),
											this.outer.isShiftDown());
								final MeleeUITouchDownPart9 _s45t9 = new MeleeUITouchDownPart9(this.outer, ordered,
										abilityToUse, rallied, attacked);
_s45t9.run();
rallied = _s45t9.rallied;attacked = _s45t9.attacked;ordered = _s45t9.ordered;
								}
							}
							if (ordered) {
								final UnitSound yesSound = attacked ? this.outer.getSelectedUnit().soundset.yesAttack
										: this.outer.getSelectedUnit().soundset.yes;new MeleeUITouchDownPart3(this.outer, yesSound, rallied).run();
							} else {
								this.outer.rightClickMove(screenX, worldScreenY);
							}
						} else {
							this.outer.rightClickMove(screenX, worldScreenY);
						}
					}
				} else {
					if (this.outer.getHoveredFrame(this.outer.rootFrame, screenCoordsVector.x,
							screenCoordsVector.y, this.outer.includeFrames,
							this.outer.ignoreFrames) != null) {
						return false;
					}

					this.outer.war3MapViewer.getClickLocation(this.outer.lastMouseClickLocation, screenX, (int) worldScreenY, true,
							true);new MeleeUITouchDownPart7(this.outer, button).run();
				}
			}
		} else {
			if (clickedUIFrame instanceof ClickableFrame) {
				this.outer.mouseDownUIFrame = (ClickableFrame) clickedUIFrame;new MeleeUITouchDownPart19(this.outer).run();
			}
		}
		return false;

	}
}
