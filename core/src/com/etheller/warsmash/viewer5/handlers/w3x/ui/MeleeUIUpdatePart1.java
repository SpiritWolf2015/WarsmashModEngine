package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import java.util.Iterator;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.TimeUtils;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.frames.SetPoint;
import com.etheller.warsmash.parsers.fdf.frames.SimpleStatusBarFrame;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderItem;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CAllianceType;

public class MeleeUIUpdatePart1 {
	public Vector2 screenCoordsVector;
	public int mouseX;
	public float deltaTime;
	public int mouseY;
	public boolean up;
	public int baseMouseY;
	public boolean right;
	public boolean left;
	public int baseMouseX;
	public String BUILDING_PATHING_PREVIEW_KEY;
	public boolean down;
	public long WORLD_FRAME_MESSAGE_FADE_DURATION;
	public final MeleeUI outer;
	public MeleeUIUpdatePart1(final MeleeUI outer, final Vector2 screenCoordsVector, final int mouseX,
			final float deltaTime, final int mouseY) {
		this.outer = outer;
		this.screenCoordsVector = screenCoordsVector;
		this.mouseX = mouseX;
		this.deltaTime = deltaTime;
		this.mouseY = mouseY;
	}

	public void run() {
		// 恢复拆分前的边缘滚屏上下文：视口边界、鼠标坐标与 outer 状态
		final int minX = this.outer.uiViewport.getScreenX();
		final int maxX = minX + this.outer.uiViewport.getScreenWidth();
		final int minY = this.outer.uiViewport.getScreenY();
		final int maxY = minY + this.outer.uiViewport.getScreenHeight();
		baseMouseX = Gdx.input.getX();
		baseMouseY = Gdx.input.getY();
		left = (mouseX <= (minX + 3)) && WarsmashConstants.CATCH_CURSOR && this.outer.userControlEnabled;
		right = (mouseX >= (maxX - 3)) && WarsmashConstants.CATCH_CURSOR && this.outer.userControlEnabled;
		up = (mouseY <= (minY + 3)) && WarsmashConstants.CATCH_CURSOR && this.outer.userControlEnabled;
		down = (mouseY >= (maxY - 3)) && WarsmashConstants.CATCH_CURSOR && this.outer.userControlEnabled;
		BUILDING_PATHING_PREVIEW_KEY = MeleeUI.BUILDING_PATHING_PREVIEW_KEY;
		WORLD_FRAME_MESSAGE_FADE_DURATION = this.outer.lastErrorMessageExpireTime
				- this.outer.lastErrorMessageFadeTime;

		if (!this.outer.allowDrag) {
			if ((this.outer.mouseOverUnit != null) && this.outer.isUnitSelectable(this.outer.mouseOverUnit)) {
				final SimpleStatusBarFrame simpleStatusBarFrame = this.outer.getHpBar();
				this.outer.positionHealthBar(simpleStatusBarFrame, this.outer.mouseOverUnit, 1.0f);
				if (this.outer.mouseOverUnit instanceof RenderUnit) {
					final RenderUnit renderUnit = (RenderUnit) this.outer.mouseOverUnit;
					if (renderUnit.getSimulationUnit().getMaximumMana() > 0) {
						final SimpleStatusBarFrame simpleStatusManaBarFrame = this.outer.getHpBar();
						this.outer.positionManaBar(simpleStatusManaBarFrame, renderUnit, 1.0f);
					}
				}
				final String hoverTipTextValue = this.outer.getWorldFrameHoverTipText(this.outer.war3MapViewer.simulation,
						this.outer.mouseOverUnit);
				this.outer.hovertipFrame.setVisible(hoverTipTextValue != null);
				if (hoverTipTextValue != null) {
					this.outer.rootFrame.setText(this.outer.hovertipText, hoverTipTextValue);
					final float predictedViewportHeight = this.outer.hovertipText.getPredictedViewportHeight()
							+ GameUI.convertY(this.outer.uiViewport, 0.009f);
					this.outer.hovertipFrame.setHeight(predictedViewportHeight);
					this.outer.hovertipFrame.setWidth(
							this.outer.hovertipText.getPredictedViewportWidth() + GameUI.convertX(this.outer.uiViewport, 0.012f));
					this.outer.hovertipFrame.positionBounds(this.outer.rootFrame, this.outer.uiViewport);
					this.outer.hovertipFrame.addSetPoint(new SetPoint(FramePoint.BOTTOM, simpleStatusBarFrame, FramePoint.TOP,
							0, GameUI.convertY(this.outer.uiViewport, 0.003f)));
				}
				if (this.outer.mouseOverUnit.getSimulationWidget().isInvulnerable()
						|| (this.outer.mouseOverUnit instanceof RenderItem)) {
					// this.outer 有点傻，目前我用它把 "Gold" 文本定位到金矿上，
					// 尽管金矿是无敌的
					simpleStatusBarFrame.setVisible(false);
				}
			} else {
				this.outer.hovertipFrame.setVisible(false);
			}
		} else if (this.outer.draggingMouseButton == Input.Buttons.LEFT) {
			final float minDragX = Math.min(this.outer.lastMouseClickLocation.x, this.outer.lastMouseDragStart.x);
			final float minDragY = Math.min(this.outer.lastMouseClickLocation.y, this.outer.lastMouseDragStart.y);
			final float maxDragX = Math.max(this.outer.lastMouseClickLocation.x, this.outer.lastMouseDragStart.x);
			final float maxDragY = Math.max(this.outer.lastMouseClickLocation.y, this.outer.lastMouseDragStart.y);
			this.outer.tempRect.set(minDragX, minDragY, maxDragX - minDragX, maxDragY - minDragY);
			this.outer.dragSelectPreviewUnitsUpcoming.clear();
			this.outer.war3MapViewer.simulation.getWorldCollision().enumUnitsInRect(this.outer.tempRect, new MeleeUIAnon202(this.outer));
			for (final RenderUnit unit : this.outer.dragSelectPreviewUnits) {
				if (!this.outer.dragSelectPreviewUnitsUpcoming.contains(unit)) {
					this.outer.war3MapViewer.clearUnitMouseOverHighlight(unit);
				}
			}
			final Set<RenderUnit> temp = this.outer.dragSelectPreviewUnits;
			this.outer.dragSelectPreviewUnits = this.outer.dragSelectPreviewUnitsUpcoming;
			this.outer.dragSelectPreviewUnitsUpcoming = temp;
		}
		if ((this.outer.selectedUnits != null) && false) {
			for (final RenderUnit unit : this.outer.selectedUnits) {
				final SimpleStatusBarFrame simpleStatusBarFrame = this.outer.getHpBar();
				this.outer.positionHealthBar(simpleStatusBarFrame, unit, 1.0f);
			}
		}
		for (int i = this.outer.hpBarFrameIndex; i < this.outer.hpBarFrames.size(); i++) {
			this.outer.hpBarFrames.get(i).setVisible(false);
		}
		if (this.outer.simpleProgressIndicator.isVisible() && (this.outer.simpleProgressIndicatorDurationRemaining > 0)) {
			// 注意：this.outer 只是某种近似，不是精确的进度条视觉
			this.outer.simpleProgressIndicatorDurationRemaining -= deltaTime;
			this.outer.simpleProgressIndicator
					.setValue(this.outer.simpleProgressIndicatorDurationRemaining / this.outer.simpleProgressIndicatorDurationMax);
			;
		}

		screenCoordsVector.set(mouseX, mouseY);
		this.outer.uiViewport.unproject(screenCoordsVector);
		this.outer.cursorFrame.setFramePointX(FramePoint.LEFT, screenCoordsVector.x);
		this.outer.cursorFrame.setFramePointY(FramePoint.BOTTOM, screenCoordsVector.y);

		if (this.outer.activeCommand != null) {
			if (this.outer.draggingItem != null) {
				this.outer.setCursorState(MenuCursorState.HOLD_ITEM);
			} else {
				this.outer.setCursorState(MenuCursorState.TARGET_CURSOR);
				this.outer.activeCommand.visit(this.outer.cursorTargetSetupVisitor.reset(baseMouseX, baseMouseY));
			}
		} else {
			if (this.outer.cursorModelInstance != null) {
				this.outer.cursorModelInstance.detach();
				this.outer.cursorModelInstance = null;
				this.outer.cursorFrame.setVisible(true);
			}
			if (this.outer.placementCursor != null) {
				this.outer.placementCursor.destroy(Gdx.gl30, this.outer.war3MapViewer.terrain.centerOffset);
				this.outer.placementCursor = null;
				this.outer.cursorFrame.setVisible(true);
			}
			if (this.outer.cursorModelUnderneathPathingRedGreenSplatModel != null) {
				this.outer.war3MapViewer.terrain.removeSplatBatchModel(BUILDING_PATHING_PREVIEW_KEY);
				this.outer.cursorModelUnderneathPathingRedGreenSplatModel = null;
			}
			if (down) {
				if (left) {
					this.outer.setCursorState(MenuCursorState.SCROLL_DOWN_LEFT);
				} else if (right) {
					this.outer.setCursorState(MenuCursorState.SCROLL_DOWN_RIGHT);
				} else {
					this.outer.setCursorState(MenuCursorState.SCROLL_DOWN);
				}
			} else if (up) {
				if (left) {
					this.outer.setCursorState(MenuCursorState.SCROLL_UP_LEFT);
				} else if (right) {
					this.outer.setCursorState(MenuCursorState.SCROLL_UP_RIGHT);
				} else {
					this.outer.setCursorState(MenuCursorState.SCROLL_UP);
				}
			} else if (left) {
				this.outer.setCursorState(MenuCursorState.SCROLL_LEFT);
			} else if (right) {
				this.outer.setCursorState(MenuCursorState.SCROLL_RIGHT);
			} else if (this.outer.mouseOverUnit != null) {
				if (this.outer.mouseOverUnit instanceof RenderUnit) {
					final RenderUnit mouseOverUnitUnit = (RenderUnit) this.outer.mouseOverUnit;
					final int playerIndex = mouseOverUnitUnit.getSimulationUnit().getPlayerIndex();
					if (!this.outer.localPlayer.hasAlliance(playerIndex, CAllianceType.PASSIVE)) {
						this.outer.setCursorState(MenuCursorState.SELECT, Color.RED);
					} else if (this.outer.localPlayer.hasAlliance(playerIndex, CAllianceType.SHARED_CONTROL)) {
						this.outer.setCursorState(MenuCursorState.SELECT, Color.GREEN);
					} else {
						this.outer.setCursorState(MenuCursorState.SELECT, Color.YELLOW);
					}
				} else {
					this.outer.setCursorState(MenuCursorState.SELECT, Color.YELLOW);
				}
			} else {
				this.outer.setCursorState(MenuCursorState.NORMAL);
			}
		}
		if (this.outer.selectedUnit != null) {
			this.outer.updateBuildTimeIndicators();
		}

		final float groundHeight = Math.max(
				this.outer.war3MapViewer.terrain.getGroundHeight(this.outer.cameraManager.target.x, this.outer.cameraManager.target.y),
				this.outer.war3MapViewer.terrain.getWaterHeight(this.outer.cameraManager.target.x, this.outer.cameraManager.target.y));
		this.outer.cameraManager.updateTargetZ(groundHeight);
		this.outer.cameraManager.updateCamera();
		if (this.outer.allowDrag && (this.outer.draggingMouseButton == Input.Buttons.MIDDLE)) {
			// 以防拖动鼠标时相机更新，同步更新我们认为的鼠标位置
			// in 3d
			this.outer.lastMouseDragCameraTargetStart.set(this.outer.cameraManager.target);
		}

		final long currentMillis = TimeUtils.millis();
		if (currentMillis > this.outer.lastErrorMessageExpireTime) {
			this.outer.errorMessageFrame.setVisible(false);
		} else if (currentMillis > this.outer.lastErrorMessageFadeTime) {
			final float fadeAlpha = (this.outer.lastErrorMessageExpireTime - currentMillis)
					/ (float) WORLD_FRAME_MESSAGE_FADE_DURATION;
			this.outer.errorMessageFrame.setAlpha(fadeAlpha);
		}
		final Iterator<GameMessage> iterator = this.outer.gameMessages.iterator();
		while (iterator.hasNext()) {
			final GameMessage gameMessage = iterator.next();
			if (currentMillis > gameMessage.lastGameMessageExpireTime) {
				this.outer.rootFrame.remove(gameMessage.stringFrame);
				iterator.remove();
			} else if (currentMillis > gameMessage.lastGameMessageFadeTime) {
				final float fadeAlpha = (gameMessage.lastGameMessageExpireTime - currentMillis)
						/ (float) (gameMessage.lastGameMessageExpireTime - gameMessage.lastGameMessageFadeTime);
				gameMessage.stringFrame.setAlpha(fadeAlpha);
			}
		}
		this.outer.musicPlayer.update();
	}
}
