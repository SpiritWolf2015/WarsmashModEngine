package com.etheller.warsmash;
import static com.etheller.warsmash.WarsmashGdxGame.*;
import com.etheller.warsmash.viewer5.SuffixPathSolver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.util.DataSourceFileHandle;
import com.etheller.warsmash.viewer5.Camera;
import com.etheller.warsmash.viewer5.CanvasProvider;
import com.etheller.warsmash.viewer5.ModelViewer;
import com.etheller.warsmash.viewer5.PathSolver;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.SolvedPath;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxComplexInstance;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxHandler;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxModel;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxViewer;
import com.etheller.warsmash.viewer5.handlers.mdx.Sequence;
import com.etheller.warsmash.viewer5.handlers.mdx.SequenceLoopMode;

	public class WarsmashGdxGameCameraManager2 {
public final WarsmashGdxGame outer;
	public WarsmashGdxGameCameraManager2(final WarsmashGdxGame outer) {
this.outer = outer;
}

		private CanvasProvider canvas;
		 Camera camera;
		private float moveSpeed;
		private float rotationSpeed;
		private float zoomFactor;
		 float horizontalAngle;
		private float verticalAngle;
		private float distance;
		private Vector3 position;
		private Vector3 target;
		private Vector3 worldUp;
		private Vector3 vecHeap;
		private Vector3 vecHeap2;
		private Quaternion quatHeap;
		private Quaternion quatHeap2;

		// An orbit camera setup example.
		// Left mouse button controls the orbit itself.
		// The right mouse button allows to move the camera and the point it's looking
		// at on the XY plane.
		// Scrolling zooms in and out.
		 void setupCamera(final Scene scene) {
			this.canvas = scene.viewer.canvas;
			this.camera = scene.camera;
			this.moveSpeed = 2;
			this.rotationSpeed = (float) (Math.PI / 180);
			this.zoomFactor = 0.1f;
			this.horizontalAngle = (float) (Math.PI / 2);
			this.verticalAngle = (float) (Math.PI / 4);
			this.distance = 500;
			this.position = new Vector3();
			this.target = new Vector3(0, 0, 50);
			this.worldUp = new Vector3(0, 0, 1);
			this.vecHeap = new Vector3();
			this.vecHeap2 = new Vector3();
			this.quatHeap = new Quaternion();
			this.quatHeap2 = new Quaternion();

			updateCamera();

//		cameraUpdate();
		}

		 void updateCamera() {
			// Limit the vertical angle so it doesn't flip.
			// Since the camera uses a quaternion, flips don't matter to it, but this feels
			// better.
			this.verticalAngle = (float) Math.min(Math.max(0.01, this.verticalAngle), Math.PI - 0.01);

			this.quatHeap.idt();
			this.quatHeap.setFromAxisRad(0, 0, 1, this.horizontalAngle);
			this.quatHeap2.idt();
			this.quatHeap2.setFromAxisRad(1, 0, 0, this.verticalAngle);
			this.quatHeap.mul(this.quatHeap2);

			this.position.set(0, 0, 1);
			this.quatHeap.transform(this.position);
			this.position.scl(this.distance);
			this.position = this.position.add(this.target);
			if (this.outer.modelCamera != null) {
				this.outer.modelCamera.getPositionTranslation(this.outer.cameraPositionTemp,
						this.outer.mainInstance.sequence, this.outer.mainInstance.frame,
						this.outer.mainInstance.counter);
				this.outer.modelCamera.getTargetTranslation(this.outer.cameraTargetTemp,
						this.outer.mainInstance.sequence, this.outer.mainInstance.frame,
						this.outer.mainInstance.counter);

				this.position.set(this.outer.modelCamera.position);
				this.target.set(this.outer.modelCamera.targetPosition);
//				this.vecHeap2.set(this.target);
//				this.vecHeap2.sub(this.position);
//				this.vecHeap.set(this.vecHeap2);
//				this.vecHeap.crs(this.worldUp);
//				this.vecHeap.crs(this.vecHeap2);
//				this.vecHeap.nor();
//				this.vecHeap.scl(this.camera.rect.height / 2f);
//				this.position.add(this.vecHeap);

				this.position.add(this.outer.cameraPositionTemp[0],
						this.outer.cameraPositionTemp[1], this.outer.cameraPositionTemp[2]);
				this.target.add(this.outer.cameraTargetTemp[0], this.outer.cameraTargetTemp[1],
						this.outer.cameraTargetTemp[2]);
				this.camera.perspective(this.outer.modelCamera.fieldOfView * 0.75f,
						Gdx.graphics.getWidth() / (float) Gdx.graphics.getHeight(),
						this.outer.modelCamera.nearClippingPlane,
						this.outer.modelCamera.farClippingPlane);
			}
			else {
				this.camera.perspective(70, this.camera.getAspect(), 100, 5000);
			}

			this.camera.moveToAndFace(this.position, this.target, this.worldUp);
		}

//	private void cameraUpdate() {
//
//	}
	}
