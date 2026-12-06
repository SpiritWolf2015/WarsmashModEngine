package com.etheller.warsmash.viewer5.handlers.w3x.ui;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Blending;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.glutils.PixmapTextureData;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.AnchorDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.datamodel.TextJustify;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector4Definition;
import com.etheller.warsmash.parsers.fdf.frames.AbstractRenderableFrame;
import com.etheller.warsmash.parsers.fdf.frames.AbstractUIFrame;
import com.etheller.warsmash.parsers.fdf.frames.FilterModeTextureFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueTextButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.SetPoint;
import com.etheller.warsmash.parsers.fdf.frames.SimpleButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.SimpleFrame;
import com.etheller.warsmash.parsers.fdf.frames.SimpleStatusBarFrame;
import com.etheller.warsmash.parsers.fdf.frames.SingleStringFrame;
import com.etheller.warsmash.parsers.fdf.frames.SpriteFrame;
import com.etheller.warsmash.parsers.fdf.frames.SpriteFrame2;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.TextureFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;
import com.etheller.warsmash.parsers.jass.RootFrameListener;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.FastNumberFormat;
import com.etheller.warsmash.util.ImageUtils;
import com.etheller.warsmash.util.RenderMathUtils;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.Bounds;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.ViewerTextureRenderable;
import com.etheller.warsmash.viewer5.gl.Extensions;
import com.etheller.warsmash.viewer5.handlers.mdx.Attachment;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxComplexInstance;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxModel;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxNode;
import com.etheller.warsmash.viewer5.handlers.mdx.ReplaceableIds;
import com.etheller.warsmash.viewer5.handlers.mdx.SequenceLoopMode;
import com.etheller.warsmash.viewer5.handlers.tga.TgaFile;
import com.etheller.warsmash.viewer5.handlers.w3x.AnimationTokens;
import com.etheller.warsmash.viewer5.handlers.w3x.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SecondaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SequenceUtils;
import com.etheller.warsmash.viewer5.handlers.w3x.SplatModel;
import com.etheller.warsmash.viewer5.handlers.w3x.SplatMover;
import com.etheller.warsmash.viewer5.handlers.w3x.TextTag;
import com.etheller.warsmash.viewer5.handlers.w3x.UnitSound;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.CameraPreset;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.CameraRates;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.GameCameraManager;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.PortraitCameraManager;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingFlags;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.Terrain;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderItem;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnitType;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.AbilityDataUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.IconUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.ItemUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.OrderButtonUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.UnitIconUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.commandbuttons.CommandButtonListener;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.commandbuttons.CommandCardActivationReceiverPreviewCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CGameplayConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItemType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CPlayerStateListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.QueueItemType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitClassification;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitStateListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUpgradeType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.UpgradeLevel;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidgetFilterFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityGenericDoNothing;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityMove;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityView;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.COrderButton;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.AbstractCAbilityBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityBuildInProgress;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityHumanBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityNagaBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityNeutralBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityNightElfBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityOrcBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityUndeadBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.cargohold.CAbilityCargoHold;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.combat.CAbilityColdArrows;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.GenericNoIconAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.GenericSingleIconActiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.GenericSingleIconPassiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.harvest.CAbilityReturnResources;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero.CAbilityHero;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero.CPrimaryAttribute;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.inventory.CAbilityInventory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.item.shop.CAbilityNeutralBuilding;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.item.shop.CAbilitySellItems;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.jass.CAbilityJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityGoldMinable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityOverlayedMine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.nightelf.root.CAbilityRoot;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityQueue;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityRally;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityReviveHero;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.upgrade.CAbilityUpgrade;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.AbilityBuilderActiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CDefenseType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CUpgradeClass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CodeKeyType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileLine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileSplash;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.data.CUnitRace;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.pathing.CBuildingPathingType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CAllianceType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerColor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRace;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRaceManagerEntry;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.JassGameEventsWar3;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.BuildOnBuildingIntersector;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CWidgetAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ExternStringMsgAbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ExternStringMsgTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.MeleeUIAbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.PointAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ResourceType;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.AbstractClickableActionFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.ClickableActionFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.ClickableFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.CommandCardCommandListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.CommandErrorListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.MultiSelectionIconListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.QueueIconListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.CScriptDialog;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.CScriptDialogButton;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.CTimerDialog;
import com.hiveworkshop.rms.parsers.mdlx.MdlxLayerFilterMode2;

public class MeleeUIMethodsPart1 {
	public Vector2 screenCoordsVector;
	public AbilityPointTarget clickLocationTemp2;
	public Vector3 clickLocationTemp;
	public final MeleeUI outer;
	public MeleeUIMethodsPart1(final MeleeUI outer, final Vector2 screenCoordsVector, final AbilityPointTarget clickLocationTemp2, final Vector3 clickLocationTemp) {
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
		}
		else if (button == Input.Buttons.BACK) {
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
			// try to interact with world
			if (this.outer.activeCommand != null) {
				if (button == Input.Buttons.RIGHT) {
					this.outer.activeCommandUnit = null;new MeleeUITouchDownPart4(this.outer).run();
				}
				else if (button == Input.Buttons.LEFT) {
					final boolean shiftDown = this.outer.isShiftDown();final MeleeUITouchDownPart8 _s45h = new MeleeUITouchDownPart8(this.outer, screenX, worldScreenY);
_s45h.run();
RenderWidget rayPickUnit = _s45h.rayPickUnit;
					if (rayPickUnit != null) {
						this.outer.useActiveCommandOnUnit(shiftDown, rayPickUnit);
					}
					else {
						this.outer.war3MapViewer.getClickLocation(clickLocationTemp, screenX, (int) worldScreenY,
								this.outer.activeCommandUnit.getSimulationUnit().isMovementOnWaterAllowed(), true);new MeleeUITouchDownPart15(this.outer, clickLocationTemp2, clickLocationTemp).run();

						if (this.outer.draggingItem != null) {
							this.outer.war3MapViewer.showConfirmation(clickLocationTemp, 0, 1, 0);new MeleeUITouchDownPart2(this.outer, shiftDown, clickLocationTemp2).run();
						}
						else {
							final ExternStringMsgTargetCheckReceiver<AbilityPointTarget> pointTargetReceiver = ExternStringMsgTargetCheckReceiver
									.getInstance();final MeleeUITouchDownPart5 _s45hA = new MeleeUITouchDownPart5(this.outer, clickLocationTemp2, pointTargetReceiver);
_s45hA.run();
Vector2 target = _s45hA.target;
							if (target != null) {
								if ((this.outer.activeCommand instanceof CAbilityAttack)
										&& (this.outer.activeCommandOrderId == OrderIds.attack)) {
									this.outer.war3MapViewer.showConfirmation(clickLocationTemp, 1, 0, 0);
								}
								else {
									this.outer.war3MapViewer.showConfirmation(clickLocationTemp, 0, 1, 0);
								}
								this.outer.unitOrderListener.issuePointOrder(
										this.outer.activeCommandUnit.getSimulationUnit().getHandleId(),
										this.outer.activeCommand.getHandleId(), this.outer.activeCommandOrderId,
										clickLocationTemp2.x, clickLocationTemp2.y, shiftDown);final MeleeUITouchDownPart1 _s45hB = new MeleeUITouchDownPart1(this.outer, clickLocationTemp2, shiftDown);
_s45hB.run();
AbilityTarget targetToUse = _s45hB.targetToUse;
								if (this.outer.activeCommand instanceof AbstractCAbilityBuild) {
									this.outer.war3MapViewer.getUiSounds().getSound("PlaceBuildingDefault")
											.play(this.outer.uiScene.audioContext, 0, 0, 0);
								}
								else if (this.outer.activeCommand instanceof CAbilityRally) {
									this.outer.war3MapViewer.getUiSounds().getSound("RallyPointPlace")
											.play(this.outer.uiScene.audioContext, 0, 0, 0);
								}
								if (!shiftDown) {
									this.outer.subMenuOrderIdStack.clear();new MeleeUITouchDownPart6(this.outer).run();
								}

							}
							else {
								if ((this.outer.activeCommandUnitTargetFilter.lastFailureMessage != null)
										&& !this.outer.activeCommandUnitTargetFilter.lastFailureMessage.isEmpty()) {
									this.outer.showInterfaceError(this.outer.activeCommandUnit.getSimulationUnit().getPlayerIndex(),
											this.outer.activeCommandUnitTargetFilter.lastFailureMessage);
								}
								else {
									final String externStringKey = pointTargetReceiver.getExternStringKey();
									if ((externStringKey != null) && !externStringKey.isEmpty()) {
										this.outer.showInterfaceError(this.outer.activeCommandUnit.getSimulationUnit().getPlayerIndex(),
												externStringKey);
									}
									else {
										this.outer.showInterfaceError(this.outer.activeCommandUnit.getSimulationUnit().getPlayerIndex(),
												CommandStringErrorKeys.MUST_TARGET_A_UNIT_WITH_THIS_ACTION);
									}
								}
							}
						}

					}
				}
			}
			else {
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
										abilityToUse = ability;new MeleeUITouchDownPart18(this.outer, targetToUse, targetWidget).run();
									}
								}
								if (abilityToUse != null) {
									this.outer.unitOrderListener.issueTargetOrder(unit.getSimulationUnit().getHandleId(),
											abilityToUse.getHandleId(), OrderIds.smart, targetToUse.getHandleId(),
											this.outer.isShiftDown());final MeleeUITouchDownPart9 _s45t9 = new MeleeUITouchDownPart9(this.outer, ordered, abilityToUse, rallied, attacked);
_s45t9.run();
rallied = _s45t9.rallied;attacked = _s45t9.attacked;
								}
							}
							if (ordered) {
								final UnitSound yesSound = attacked ? this.outer.getSelectedUnit().soundset.yesAttack
										: this.outer.getSelectedUnit().soundset.yes;new MeleeUITouchDownPart3(this.outer, yesSound, rallied).run();
							}
							else {
								this.outer.rightClickMove(screenX, worldScreenY);
							}
						}
						else {
							this.outer.rightClickMove(screenX, worldScreenY);
						}
					}
				}
				else {
					if (this.outer.getHoveredFrame(this.outer.rootFrame, screenCoordsVector.x, screenCoordsVector.y, this.outer.includeFrames,
							this.outer.ignoreFrames) != null) {
						return false;
					}

					this.outer.war3MapViewer.getClickLocation(this.outer.lastMouseClickLocation, screenX, (int) worldScreenY, true,
							true);new MeleeUITouchDownPart7(this.outer, button).run();
				}
			}
		}
		else {
			if (clickedUIFrame instanceof ClickableFrame) {
				this.outer.mouseDownUIFrame = (ClickableFrame) clickedUIFrame;new MeleeUITouchDownPart19(this.outer).run();
			}
		}
		return false;

	}
}
