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
import com.etheller.warsmash.parsers.jass.Jass2.RootFrameListener;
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

public class WarsmashGdxFDFTestRenderScreenRootFrameListener implements RootFrameListener {
	private final WarsmashGdxFDFTestRenderScreen outer;
private final DataTable musicSLK;

	public WarsmashGdxFDFTestRenderScreenRootFrameListener(final WarsmashGdxFDFTestRenderScreen outer, final DataTable musicSLK) {
		this.outer = outer;
this.musicSLK = musicSLK;
	}

						@Override
						public void onCreate(final GameUI rootFrame) {
//						WarsmashGdxMapGame.this.viewer.setGameUI(rootFrame);

							if (WarsmashConstants.ENABLE_MUSIC) {
								final String musicField = rootFrame.getSkinField("GlueMusic");
								final String[] musics = musicField.split(";");
								String musicPath = musics[(int) (Math.random() * musics.length)];
								if (this.musicSLK.get(musicPath) != null) {
									musicPath = this.musicSLK.get(musicPath).getField("FileNames");
								}
								final String[] moreSplitMusics = musicPath.split(",");
								final String finalMusicPath = moreSplitMusics[(int) (Math.random()
										* moreSplitMusics.length)];
								final Music music = Gdx.audio.newMusic(new DataSourceFileHandle(
										this.outer.viewer.dataSource, finalMusicPath));
//							music.setVolume(0.2f);
								music.setLooping(true);
								music.play();
								this.outer.currentMusic = music;
							}

							this.outer.singleModelScene(
									this.outer.scene,
									rootFrame.getSkinField("GlueSpriteLayerBackground"), "Stand");
							this.outer.modelCamera = this.outer.mainModel.cameras
									.get(0);
						}
					}
