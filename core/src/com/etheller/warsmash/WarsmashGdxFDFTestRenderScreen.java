package com.etheller.warsmash;
import com.etheller.warsmash.viewer5.SuffixPathSolver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.jass.RootFrameListener;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.util.DataSourceFileHandle;
import com.etheller.warsmash.util.ImageUtils;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.Camera;
import com.etheller.warsmash.viewer5.CanvasProvider;
import com.etheller.warsmash.viewer5.FogSettings;
import com.etheller.warsmash.viewer5.Model;
import com.etheller.warsmash.viewer5.ModelInstance;
import com.etheller.warsmash.viewer5.ModelViewer;
import com.etheller.warsmash.viewer5.PathSolver;
import com.etheller.warsmash.viewer5.RenderBatch;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.SolvedPath;
import com.etheller.warsmash.viewer5.TextureMapper;
import com.etheller.warsmash.viewer5.handlers.ModelHandler;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxComplexInstance;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxHandler;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxModel;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxViewer;
import com.etheller.warsmash.viewer5.handlers.mdx.Sequence;
import com.etheller.warsmash.viewer5.handlers.mdx.SequenceLoopMode;
import com.etheller.warsmash.viewer5.handlers.w3x.SequenceUtils;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.TestUI;

public class WarsmashGdxFDFTestRenderScreen implements InputProcessor, Screen, SingleModelScreen {
	private static final Logger LOGGER = LogManager.getLogger(WarsmashGdxFDFTestRenderScreen.class);

	private static final boolean ENABLE_AUDIO = true;
	private DataSource codebase;
	MdxViewer viewer;
	private MdxModel model;
	private WarsmashGdxFDFTestRenderScreenCameraManager2 cameraManager;
	private final Rectangle tempRect = new Rectangle();

	// libGDX stuff
	private OrthographicCamera uiCamera;
	private SpriteBatch batch;
	private Viewport uiViewport;
	private GlyphLayout glyphLayout;

	private final DataTable warsmashIni;
	private Scene uiScene;
	private Texture solidGreenTexture;
	private TestUI menuUI;
	private final WarsmashGdxMultiScreenGame game;
	Music currentMusic;
	private boolean hasPlayedStandHack = false;
	private boolean loaded = false;
	private final String finalFileToLoad;

	public WarsmashGdxFDFTestRenderScreen(final DataTable warsmashIni, final WarsmashGdxMultiScreenGame game,
			final String finalFileToLoad) {
		this.warsmashIni = warsmashIni;
		this.game = game;
		this.finalFileToLoad = finalFileToLoad;
	}

	@Override
	public void show() {
		if (!this.loaded) {
			this.loaded = true;
			final ByteBuffer tempByteBuffer = ByteBuffer.allocateDirect(4);
			tempByteBuffer.order(ByteOrder.LITTLE_ENDIAN);
			final IntBuffer temp = tempByteBuffer.asIntBuffer();
//
			Gdx.gl30.glGenVertexArrays(1, temp);
			WarsmashGdxGame.VAO = temp.get(0);

			Gdx.gl30.glBindVertexArray(WarsmashGdxGame.VAO);

			final String renderer = Gdx.gl.glGetString(GL20.GL_RENDERER);
			LOGGER.error("Renderer: " + renderer);

			this.codebase = WarsmashGdxMapScreen.parseDataSources(this.warsmashIni);
			this.viewer = new MdxViewer(this.codebase, this.game, Vector3.Zero);

			this.viewer.addHandler(new MdxHandler());
			this.viewer.enableAudio();

			this.scene = this.viewer.addSimpleScene();
			this.scene.enableAudio();

			this.uiScene = this.viewer.addSimpleScene();
			this.uiScene.alpha = true;
			if (ENABLE_AUDIO) {
				this.uiScene.enableAudio();
			}
			final int width = Gdx.graphics.getWidth();
			final int height = Gdx.graphics.getHeight();

			this.glyphLayout = new GlyphLayout();

			// Constructs a new OrthographicCamera, using the given viewport width and
			// height
			// Height is multiplied by aspect ratio.
			this.uiCamera = new OrthographicCamera();
			int aspect3By4Width;
			int aspect3By4Height;
			if (width < ((height * 4) / 3)) {
				aspect3By4Width = width;
				aspect3By4Height = (width * 3) / 4;
			}
			else {
				aspect3By4Width = (height * 4) / 3;
				aspect3By4Height = height;
			}
			this.uiViewport = new FitViewport(aspect3By4Width, aspect3By4Height, this.uiCamera);
			this.uiViewport.update(width, height);

			this.uiCamera.position.set(getMinWorldWidth() / 2, getMinWorldHeight() / 2, 0);
			this.uiCamera.update();

			this.batch = new SpriteBatch();

			this.solidGreenTexture = ImageUtils.getAnyExtensionTexture(this.viewer.dataSource,
					"ReplaceableTextures\\TeamColor\\TeamColor06.blp");

			this.cameraManager = new WarsmashGdxFDFTestRenderScreenCameraManager2(this);
			this.cameraManager.setupCamera(this.scene);

			LOGGER.info("Loaded");
			Gdx.gl30.glClearColor(0.0f, 0.0f, 0.0f, 1);
			final DataTable musicSLK = new DataTable(StringBundle.EMPTY);
			final String musicSLKPath = "UI\\SoundInfo\\Music.SLK";
			if (this.viewer.dataSource.has(musicSLKPath)) {
				try (InputStream miscDataTxtStream = this.viewer.dataSource.getResourceAsStream(musicSLKPath)) {
					musicSLK.readSLK(miscDataTxtStream);
				}
				catch (final IOException e) {
					LOGGER.catching(e);
				}
			}

			this.menuUI = new TestUI(this.viewer.dataSource, this.uiViewport, this.uiScene, this.viewer, this.game,
					this, this.warsmashIni, new WarsmashGdxFDFTestRenderScreenRootFrameListener(this, musicSLK), this.finalFileToLoad);

			final ModelInstance libgdxContentInstance = new WarsmashGdxFDFTestRenderScreenLibGDXContentLayerModel2(this, null, this.viewer, "",
					PathSolver.DEFAULT, "").addInstance();
			libgdxContentInstance.setLocation(0f, 0f, -0.5f);
			libgdxContentInstance.setScene(this.uiScene);
			this.menuUI.main();

			updateUIScene();

			resize(width, height);
		}

		Gdx.input.setInputProcessor(this);
		if (this.currentMusic != null) {
			this.currentMusic.play();
		}

	}

	private float getMinWorldWidth() {
		if (this.uiViewport instanceof ExtendViewport) {
			return ((ExtendViewport) this.uiViewport).getMinWorldWidth();
		}
		return this.uiViewport.getWorldWidth();
	}

	private float getMinWorldHeight() {
		if (this.uiViewport instanceof ExtendViewport) {
			return ((ExtendViewport) this.uiViewport).getMinWorldHeight();
		}
		return this.uiViewport.getWorldHeight();
	}

	private void updateUIScene() {
		this.tempRect.x = this.uiViewport.getScreenX();
		this.tempRect.y = this.uiViewport.getScreenY();
		this.tempRect.width = this.uiViewport.getScreenWidth();
		this.tempRect.height = this.uiViewport.getScreenHeight();
		this.uiScene.camera.viewport(this.tempRect);
		final float worldWidth = this.uiViewport.getWorldWidth();
		final float worldHeight = this.uiViewport.getWorldHeight();
		final float xScale = worldWidth / getMinWorldWidth();
		final float yScale = worldHeight / getMinWorldHeight();
		final float uiSceneWidth = 0.8f * xScale;
		final float uiSceneHeight = 0.6f * yScale;
		final float uiSceneX = (0.8f - uiSceneWidth) / 2;
		final float uiSceneY = (0.6f - uiSceneHeight) / 2;
		this.uiScene.camera.ortho(uiSceneX, uiSceneWidth + uiSceneX, uiSceneY, uiSceneHeight + uiSceneY, -1024f, 1024);
	}

	void makeDruidSquare(final Scene scene) {
		final MdxModel model2 = (MdxModel) this.viewer.load("units\\nightelf\\druidoftheclaw\\druidoftheclaw.mdx",
				new SuffixPathSolver(), null);
		makePerfectSquare(scene, model2, 15);
	}

	void singleAcolyteScene(final Scene scene) {
		final MdxModel model2 = (MdxModel) this.viewer.load("units\\undead\\acolyte\\acolyte.mdx", new SuffixPathSolver(), null);

		final MdxComplexInstance instance3 = (MdxComplexInstance) model2.addInstance(0);

		instance3.setScene(scene);

		int animIndex = 0;
		for (final Sequence s : model2.getSequences()) {
			if (s.getName().toLowerCase().startsWith("stand work")) {
				animIndex = model2.getSequences().indexOf(s);
			}
		}
		instance3.setSequence(animIndex);

		instance3.setSequenceLoopMode(SequenceLoopMode.ALWAYS_LOOP);
	}

	void singleModelScene(final Scene scene, final String path, final String animName) {
		final MdxModel model2 = War3MapViewer.loadModelMdx(this.viewer.dataSource, this.viewer, path, new SuffixPathSolver(), null);

		final MdxComplexInstance instance3 = (MdxComplexInstance) model2.addInstance(0);

		instance3.setScene(scene);

		int animIndex = 0;
		for (final Sequence s : model2.getSequences()) {
			if (s.getName().toLowerCase().startsWith(animName)) {
				animIndex = model2.getSequences().indexOf(s);
				break;
			}
		}
		instance3.setSequence(animIndex);

		instance3.setSequenceLoopMode(SequenceLoopMode.NEVER_LOOP);
		this.mainInstance = instance3;
		this.mainModel = model2;
	}

	@Override
	public void setModel(final String path, final FogSettings fogSettings) {
		if (this.mainInstance != null) {
			this.mainInstance.detach();
		}
		if (path == null) {
			this.modelCamera = null;
			this.mainInstance = null;
			this.mainModel = null;
		}
		else {
			singleModelScene(this.scene, path, "birth");
			WarsmashGdxFDFTestRenderScreen.this.modelCamera = WarsmashGdxFDFTestRenderScreen.this.mainModel.cameras
					.get(0);
			// this hack is because we only have the queued animation system in RenderWidget
			// which is stupid and back and needs to get moved to the model instance
			// itself... our model instance class is a
			// hacky replica of a model viewer tool with a bunch of irrelevant loop type
			// settings instead of what it should be
			this.hasPlayedStandHack = false;
		}
		if (fogSettings != null) {
			this.scene.fogSettings.style = fogSettings.style;
			this.scene.fogSettings.color = fogSettings.color;
			this.scene.fogSettings.density = fogSettings.density;
			this.scene.fogSettings.start = fogSettings.start;
			this.scene.fogSettings.end = fogSettings.end;
//			if (this.modelCamera != null) {
//				this.scene.fogSettings.start = (fogSettings.start - this.modelCamera.nearClippingPlane)
//						/ (this.modelCamera.farClippingPlane - this.modelCamera.nearClippingPlane);
//				this.scene.fogSettings.end = (fogSettings.end - this.modelCamera.nearClippingPlane)
//						/ (this.modelCamera.farClippingPlane - this.modelCamera.nearClippingPlane);
//			}
		}

	}

	void acolytesHarvestingScene(final Scene scene) {

		final MdxModel acolyteModel = (MdxModel) this.viewer.load("units\\undead\\acolyte\\acolyte.mdx",
				new SuffixPathSolver(), null);
		final MdxModel mineEffectModel = (MdxModel) this.viewer
				.load("abilities\\spells\\undead\\undeadmine\\undeadminecircle.mdx", new SuffixPathSolver(), null);
		for (int i = 0; i < 5; i++) {
			final MdxComplexInstance acolyteInstance = (MdxComplexInstance) acolyteModel.addInstance(0);

			acolyteInstance.setScene(scene);

			int animIndex = i % acolyteModel.getSequences().size();
			for (final Sequence s : acolyteModel.getSequences()) {
				if (s.getName().toLowerCase().startsWith("stand work")) {
					animIndex = acolyteModel.getSequences().indexOf(s);
				}
			}
			acolyteInstance.setSequence(animIndex);

			acolyteInstance.setSequenceLoopMode(SequenceLoopMode.ALWAYS_LOOP);

			final double angle = ((Math.PI * 2) / 5) * i;
			acolyteInstance.localLocation.x = (float) Math.cos(angle) * 256;
			acolyteInstance.localLocation.y = (float) Math.sin(angle) * 256;
			acolyteInstance.localRotation.setFromAxisRad(0, 0, 1, (float) (angle + Math.PI));

			final MdxComplexInstance effectInstance = (MdxComplexInstance) mineEffectModel.addInstance(0);

			effectInstance.setScene(scene);

			effectInstance.setSequence(1);

			effectInstance.setSequenceLoopMode(SequenceLoopMode.ALWAYS_LOOP);
			effectInstance.localLocation.x = (float) Math.cos(angle) * 256;
			effectInstance.localLocation.y = (float) Math.sin(angle) * 256;
			effectInstance.localRotation.setFromAxisRad(0, 0, 1, (float) angle);

		}
		final MdxModel mineModel = (MdxModel) this.viewer.load("buildings\\undead\\hauntedmine\\hauntedmine.mdx",
				new SuffixPathSolver(), null);
		final MdxComplexInstance mineInstance = (MdxComplexInstance) mineModel.addInstance(0);

		mineInstance.setScene(scene);

		mineInstance.setSequence(2);

		mineInstance.setSequenceLoopMode(SequenceLoopMode.ALWAYS_LOOP);
	}

	void acolytesHarvestingSceneJoke2(final Scene scene) {

		final MdxModel acolyteModel = (MdxModel) this.viewer.load("units\\undead\\acolyte\\acolyte.mdx",
				new SuffixPathSolver(), null);
		final MdxModel mineEffectModel = (MdxModel) this.viewer
				.load("abilities\\spells\\undead\\undeadmine\\undeadminecircle.mdx", new SuffixPathSolver(), null);
		for (int i = 0; i < 5; i++) {
			final MdxComplexInstance acolyteInstance = (MdxComplexInstance) acolyteModel.addInstance(0);

			acolyteInstance.setScene(scene);

			int animIndex = i % acolyteModel.getSequences().size();
			for (final Sequence s : acolyteModel.getSequences()) {
				if (s.getName().toLowerCase().startsWith("stand work")) {
					animIndex = acolyteModel.getSequences().indexOf(s);
				}
			}
			acolyteInstance.setSequence(animIndex);

			acolyteInstance.setSequenceLoopMode(SequenceLoopMode.ALWAYS_LOOP);

			final double angle = ((Math.PI * 2) / 5) * i;
			acolyteInstance.localLocation.x = (float) Math.cos(angle) * 256;
			acolyteInstance.localLocation.y = (float) Math.sin(angle) * 256;
			acolyteInstance.localRotation.setFromAxisRad(0, 0, 1, (float) (angle + Math.PI));

			final MdxComplexInstance effectInstance = (MdxComplexInstance) mineEffectModel.addInstance(0);

			effectInstance.setScene(scene);

			effectInstance.setSequence(1);

			effectInstance.setSequenceLoopMode(SequenceLoopMode.ALWAYS_LOOP);
			effectInstance.localLocation.x = (float) Math.cos(angle) * 256;
			effectInstance.localLocation.y = (float) Math.sin(angle) * 256;
			effectInstance.localRotation.setFromAxisRad(0, 0, 1, (float) angle);

		}
		final MdxModel mineModel = (MdxModel) this.viewer.load("units\\orc\\spiritwolf\\spiritwolf.mdx",
				new SuffixPathSolver(), null);
		final MdxComplexInstance mineInstance = (MdxComplexInstance) mineModel.addInstance(0);

		mineInstance.setScene(scene);

		mineInstance.setSequence(0);
		mineInstance.localScale.x = 2;
		mineInstance.localScale.y = 2;
		mineInstance.localScale.z = 2;

		mineInstance.setSequenceLoopMode(SequenceLoopMode.ALWAYS_LOOP);
		final MdxModel mineModel2 = (MdxModel) this.viewer
				.load("abilities\\spells\\undead\\unsummon\\unsummontarget.mdx", new SuffixPathSolver(), null);
		final MdxComplexInstance mineInstance2 = (MdxComplexInstance) mineModel2.addInstance(0);

		mineInstance2.setScene(scene);

		mineInstance2.setSequence(0);

		mineInstance2.setSequenceLoopMode(SequenceLoopMode.ALWAYS_LOOP);
	}

	void makeFourHundred(final Scene scene, final MdxModel model2) {
		for (int i = 0; i < 400; i++) {
			final MdxComplexInstance instance3 = (MdxComplexInstance) model2.addInstance(0);
			instance3.localLocation.x = ((i % 20) - 10) * 128;
			instance3.localLocation.y = ((i / 20) - 10) * 128;

			instance3.setScene(scene);

			final int animIndex = i % model2.getSequences().size();
			instance3.setSequence(animIndex);

			instance3.setSequenceLoopMode(SequenceLoopMode.ALWAYS_LOOP);
		}
	}

	void makePerfectSquare(final Scene scene, final MdxModel model2, final int n) {
		final int n2 = n * n;
		for (int i = 0; i < n2; i++) {
			final MdxComplexInstance instance3 = (MdxComplexInstance) model2.addInstance(0);
			instance3.localLocation.x = ((i % n) - (n / 2)) * 128;
			instance3.localLocation.y = ((i / n) - (n / 2)) * 128;

			instance3.setScene(scene);

			final int animIndex = i % model2.getSequences().size();
			instance3.setSequence(animIndex);

			instance3.setSequenceLoopMode(SequenceLoopMode.ALWAYS_LOOP);
		}
	}

	public static void bindDefaultVertexArray() {
		Gdx.gl30.glBindVertexArray(WarsmashGdxGame.VAO);
	}

	private final int frame = 0;
	 MdxComplexInstance mainInstance;
	MdxModel mainModel;
	com.etheller.warsmash.viewer5.handlers.mdx.Camera modelCamera;
	 final float[] cameraPositionTemp = new float[3];
	 final float[] cameraTargetTemp = new float[3];
	private final boolean firstFrame = true;
	Scene scene;

	@Override
	public void render(final float delta) {

		Gdx.gl30.glEnable(GL30.GL_SCISSOR_TEST);
		final float deltaTime = Gdx.graphics.getDeltaTime();
		Gdx.gl30.glBindVertexArray(WarsmashGdxGame.VAO);
		this.cameraManager.updateCamera();
		this.menuUI.update(deltaTime);
		if ((this.mainInstance != null) && this.mainInstance.sequenceEnded
				&& (((this.mainModel.getSequences().get(this.mainInstance.sequence).getFlags() & 0x1) == 0)
						|| !this.hasPlayedStandHack)) {
			SequenceUtils.randomStandSequence(this.mainInstance);
			this.hasPlayedStandHack = true;
		}
		this.viewer.updateAndRender();

		Gdx.gl30.glDisable(GL30.GL_SCISSOR_TEST);

		Gdx.gl30.glDisable(GL30.GL_CULL_FACE);

		this.viewer.webGL.useShaderProgram(null);

		Gdx.gl30.glActiveTexture(GL30.GL_TEXTURE0);
	}

	@Override
	public void dispose() {
		this.menuUI.dispose();
	}

	@Override
	public void resize(final int width, final int height) {
		this.tempRect.width = width;
		this.tempRect.height = height;
		final float fourThirdsHeight = (this.tempRect.height * 4) / 3;
		if (fourThirdsHeight < this.tempRect.width) {
			final float dx = this.tempRect.width - fourThirdsHeight;
			this.tempRect.width = fourThirdsHeight;
			this.tempRect.x = dx / 2;
		}
		else {
			final float threeFourthsWidth = (this.tempRect.width * 3) / 4;
			if (threeFourthsWidth < this.tempRect.height) {
				final float dy = this.tempRect.height - threeFourthsWidth;
				this.tempRect.height = threeFourthsWidth;
				this.tempRect.y = dy;
			}
		}
		this.cameraManager.camera.viewport(this.tempRect);

//		super.resize(width, height);

		this.uiViewport.update(width, height);
		this.uiCamera.position.set(getMinWorldWidth() / 2, getMinWorldHeight() / 2, 0);

		this.menuUI.resize();
		updateUIScene();

	}



	public DataSource getCodebase() {
		return this.codebase;
	}

	@Override
	public boolean keyDown(final int keycode) {
		return this.menuUI.keyDown(keycode);
	}

	@Override
	public boolean keyUp(final int keycode) {
		return this.menuUI.keyUp(keycode);
	}

	@Override
	public boolean keyTyped(final char character) {
		return this.menuUI.keyTyped(character);
	}

	@Override
	public boolean touchDown(final int screenX, final int screenY, final int pointer, final int button) {
		final float worldScreenY = this.game.getHeight() - screenY;

		if (this.menuUI.touchDown(screenX, screenY, worldScreenY, button)) {
			return false;
		}
		return false;
	}

	@Override
	public boolean touchUp(final int screenX, final int screenY, final int pointer, final int button) {
		final float worldScreenY = this.game.getHeight() - screenY;

		if (this.menuUI.touchUp(screenX, screenY, worldScreenY, button)) {
			return false;
		}
		return false;
	}

	@Override
	public boolean touchDragged(final int screenX, final int screenY, final int pointer) {
		final float worldScreenY = this.game.getHeight() - screenY;
		if (this.menuUI.touchDragged(screenX, screenY, worldScreenY, pointer)) {
			return false;
		}
		return false;
	}

	@Override
	public boolean mouseMoved(final int screenX, final int screenY) {
		final float worldScreenY = this.game.getHeight() - screenY;
		if (this.menuUI.mouseMoved(screenX, screenY, worldScreenY)) {
			return false;
		}
		return false;
	}

	@Override
	public boolean scrolled(final float amountX, final float amountY) {
		return false;
	}

	@Override
	public boolean touchCancelled(final int screenX, final int screenY, final int pointer, final int button) {
		return false;
	}

	 void renderLibGDXContent() {

		Gdx.gl30.glDisable(GL30.GL_SCISSOR_TEST);

		Gdx.gl30.glDisable(GL30.GL_CULL_FACE);

		this.viewer.webGL.useShaderProgram(null);

		Gdx.gl30.glActiveTexture(GL30.GL_TEXTURE0);

		this.uiViewport.apply();
		this.batch.setProjectionMatrix(this.uiCamera.combined);
		this.batch.begin();
		this.menuUI.render(this.batch, this.glyphLayout);
		this.batch.end();

		Gdx.gl30.glEnable(GL30.GL_SCISSOR_TEST);
		Gdx.gl30.glBindVertexArray(WarsmashGdxGame.VAO);
	}





	@Override
	public void hide() {
		if (this.currentMusic != null) {
			this.currentMusic.stop();
		}
		this.menuUI.hide();
	}

	@Override
	public void pause() {
	}

	@Override
	public void resume() {
	}

	@Override
	public void alternateModelToBattlenet() {
		LOGGER.error(
				"alternateModelToBattlenet() on background not supported for FDF test render screen... TODO write better code here");
	}

	@Override
	public void unAlternateModelBackToNormal() {
		LOGGER.error(
				"alternateModelToBattlenet() on background not supported for FDF test render screen... TODO write better code here");
	}
}
