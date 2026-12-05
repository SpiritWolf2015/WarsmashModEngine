package com.etheller.warsmash.desktop.editor.mdx.ui;
import static com.etheller.warsmash.desktop.editor.mdx.ui.YseraPanel.*;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl.LwjglCanvas;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Vector3;
import com.etheller.warsmash.WarsmashPreviewApplication;
import com.etheller.warsmash.desktop.editor.mdx.listeners.YseraGUIListener;
import com.etheller.warsmash.desktop.editor.util.ExceptionPopup;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.PortraitCameraManager;
import com.hiveworkshop.rms.parsers.mdlx.MdlxModel;

	public  final class CameraMouseHandler implements InputProcessor {
		int lastX, lastY;
		final Vector3 screenDimension = new Vector3();
		int button;
		final WarsmashPreviewApplication warsmashPreviewApplication;

		public CameraMouseHandler(final WarsmashPreviewApplication warsmashPreviewApplication) {
			this.warsmashPreviewApplication = warsmashPreviewApplication;
		}

		@Override
		public boolean keyDown(final int keycode) {
			// TODO Auto-generated method stub
			return false;
		}

		@Override
		public boolean keyUp(final int keycode) {
			// TODO Auto-generated method stub
			return false;
		}

		@Override
		public boolean keyTyped(final char character) {
			// TODO Auto-generated method stub
			return false;
		}

		@Override
		public boolean touchDown(final int screenX, final int screenY, final int pointer, final int button) {
			this.lastX = screenX;
			this.lastY = screenY;
			this.button = button;
			return false;
		}

		@Override
		public boolean touchUp(final int screenX, final int screenY, final int pointer, final int button) {
			// TODO Auto-generated method stub
			return false;
		}

		@Override
		public boolean touchDragged(final int screenX, final int screenY, final int pointer) {
			final int newX = screenX;
			final int newY = screenY;
			final int dx = newX - this.lastX;
			final int dy = newY - this.lastY;
			final PortraitCameraManager cameraManager = this.warsmashPreviewApplication.getCameraManager();
			if (this.button == Input.Buttons.RIGHT) {
				this.screenDimension.set(-1, 0, 0);
				this.screenDimension.unrotate(cameraManager.camera.viewProjectionMatrix);
				cameraManager.target.add(this.screenDimension.nor().scl(dx * 5));
				this.screenDimension.set(0, 1, 0);
				this.screenDimension.unrotate(cameraManager.camera.viewProjectionMatrix);
				cameraManager.target.add(this.screenDimension.nor().scl(dy * 5));
			}
			else if (this.button == Input.Buttons.LEFT) {
				cameraManager.horizontalAngle -= Math.toRadians(dx);
				cameraManager.verticalAngle -= Math.toRadians(dy);
			}
			this.lastX = newX;
			this.lastY = newY;
			return false;
		}

		@Override
		public boolean mouseMoved(final int screenX, final int screenY) {
			// TODO Auto-generated method stub
			return false;
		}

		@Override
		public boolean scrolled(final float amountX, final float amountY) {
			final PortraitCameraManager cameraManager = this.warsmashPreviewApplication.getCameraManager();
			cameraManager.distance += amountY * 100;
			return false;
		}

		@Override
		public boolean touchCancelled(final int screenX, final int screenY, final int pointer, final int button) {
			return false;
		}
	}
