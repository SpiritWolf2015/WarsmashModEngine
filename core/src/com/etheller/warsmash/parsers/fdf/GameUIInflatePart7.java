package com.etheller.warsmash.parsers.fdf;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.fdfparser.FDFParser;
import com.etheller.warsmash.fdfparser.FrameDefinitionVisitor;
import com.etheller.warsmash.parsers.fdf.datamodel.AnchorDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.BackdropCornerFlags;
import com.etheller.warsmash.parsers.fdf.datamodel.ControlStyle;
import com.etheller.warsmash.parsers.fdf.datamodel.FontDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FontFlags;
import com.etheller.warsmash.parsers.fdf.datamodel.FrameClass;
import com.etheller.warsmash.parsers.fdf.datamodel.FrameDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.datamodel.FrameTemplateEnvironment;
import com.etheller.warsmash.parsers.fdf.datamodel.MenuItem;
import com.etheller.warsmash.parsers.fdf.datamodel.SetPointDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.TextJustify;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector2Definition;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector4Definition;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.FrameDefinitionField;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.StringPairFrameDefinitionField;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.visitor.GetMenuItemFieldVisitor;
import com.etheller.warsmash.parsers.fdf.frames.AbstractUIFrame;
import com.etheller.warsmash.parsers.fdf.frames.BackdropFrame;
import com.etheller.warsmash.parsers.fdf.frames.CheckBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.ClickConsumingTextureFrame;
import com.etheller.warsmash.parsers.fdf.frames.ControlFrame;
import com.etheller.warsmash.parsers.fdf.frames.EditBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.FilterModeTextureFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueTextButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.ListBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.MenuFrame;
import com.etheller.warsmash.parsers.fdf.frames.MenuFrameMenuClickListener;
import com.etheller.warsmash.parsers.fdf.frames.PopupMenuFrame;
import com.etheller.warsmash.parsers.fdf.frames.ScrollBarFrame;
import com.etheller.warsmash.parsers.fdf.frames.SetPoint;
import com.etheller.warsmash.parsers.fdf.frames.SimpleButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.SimpleFrame;
import com.etheller.warsmash.parsers.fdf.frames.SimpleStatusBarFrame;
import com.etheller.warsmash.parsers.fdf.frames.SpriteFrame;
import com.etheller.warsmash.parsers.fdf.frames.SpriteFrame2;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.TextAreaFrame;
import com.etheller.warsmash.parsers.fdf.frames.TextButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.TextureFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.WTS;
import com.etheller.warsmash.util.ImageUtils;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.handlers.AbstractMdxModelViewer;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxModel;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.FocusableFrame;
import com.hiveworkshop.rms.parsers.mdlx.MdlxLayerFilterMode2;

public class GameUIInflatePart7 {
	public Viewport viewport2;
	public UIFrame inflatedFrame;
	public UIFrame parent;
	public Logger LOGGER;
	public boolean tileBackground;
	public boolean DEBUG_LOG;
	public FrameDefinition frameDefinition;
	public boolean inDecorateFileNames;
	public final GameUI outer;
	public GameUIInflatePart7(final GameUI outer, final Viewport viewport2, final UIFrame inflatedFrame, final UIFrame parent, final Logger LOGGER, final boolean tileBackground, final boolean DEBUG_LOG, final FrameDefinition frameDefinition, final boolean inDecorateFileNames) {
		this.outer = outer;
		this.viewport2 = viewport2;
		this.inflatedFrame = inflatedFrame;
		this.parent = parent;
		this.LOGGER = LOGGER;
		this.tileBackground = tileBackground;
		this.DEBUG_LOG = DEBUG_LOG;
		this.frameDefinition = frameDefinition;
		this.inDecorateFileNames = inDecorateFileNames;

	}

	public void run() {

									final boolean mirrored = frameDefinition.has("BackdropMirrored");
									String backgroundString = frameDefinition.getString("BackdropBackground");
									String cornerFlagsString = frameDefinition.getString("BackdropCornerFlags");
									if (cornerFlagsString == null) {
										cornerFlagsString = "";
									}
									final EnumSet<BackdropCornerFlags> cornerFlags = BackdropCornerFlags
											.parseCornerFlags(cornerFlagsString);
									final Float cornerSizeNullable = frameDefinition.getFloat("BackdropCornerSize");
									final float cornerSize = GameUI.convertX(viewport2,
											cornerSizeNullable == null ? 0.0f : cornerSizeNullable);
									final Float backgroundSizeNullable = frameDefinition.getFloat("BackdropBackgroundSize");
									final float backgroundSize = GameUI.convertX(viewport2,
											backgroundSizeNullable == null ? 0.0f : backgroundSizeNullable);
									Vector4Definition backgroundInsets = frameDefinition.getVector4("BackdropBackgroundInsets");
									if (backgroundInsets != null) {
										backgroundInsets = new Vector4Definition(GameUI.convertX(viewport2, backgroundInsets.getX()),
												GameUI.convertY(viewport2, backgroundInsets.getW()),
												GameUI.convertX(viewport2, backgroundInsets.getZ()),
												GameUI.convertY(viewport2, backgroundInsets.getY()));
									}
									else {
										backgroundInsets = new Vector4Definition(0, 0, 0, 0);
									}
									final boolean decorateFileNames = frameDefinition.has("DecorateFileNames") || inDecorateFileNames;
									String edgeFileString = frameDefinition.getString("BackdropEdgeFile");
									if (DEBUG_LOG) {
										LOGGER.info(frameDefinition.getName() + " wants edge file: " + edgeFileString);
									}
									if (decorateFileNames && (edgeFileString != null)) {
										edgeFileString = this.outer.trySkinField(edgeFileString);
									}
									if (decorateFileNames && (edgeFileString != null)) {
										backgroundString = this.outer.trySkinField(backgroundString);
									}
									final Texture background = backgroundString == null ? null : this.outer.loadTexture(backgroundString);
									final Texture edgeFile = edgeFileString == null ? null : this.outer.loadTexture(edgeFileString);
									if (DEBUG_LOG) {
										LOGGER.info(frameDefinition.getName() + " got edge file: " + edgeFile);
									}

									final BackdropFrame backdropFrame = new BackdropFrame(frameDefinition.getName(), parent,
											decorateFileNames, tileBackground, background, cornerFlags, cornerSize, backgroundSize,
											backgroundInsets, edgeFile, mirrored);
									this.outer.nameToFrame.put(frameDefinition.getName(), backdropFrame);
									for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
										backdropFrame.add(this.outer.inflate(childDefinition, backdropFrame, frameDefinition, decorateFileNames));
									}
									inflatedFrame = backdropFrame;
	}
}
