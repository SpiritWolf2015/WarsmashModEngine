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

public class GameUIInflatePart5 {
	public FrameDefinition parentDefinitionIfAvailable;
	public Viewport viewport2;
	public TextAreaFrame controlFrame;
	public FrameDefinition frameDefinition;
	public BitmapFont frameFont;
	public boolean inDecorateFileNames;
	public UIFrame inflatedFrame;
	public final GameUI outer;
	public GameUIInflatePart5(final GameUI outer, final FrameDefinition parentDefinitionIfAvailable, final Viewport viewport2, final TextAreaFrame controlFrame, final FrameDefinition frameDefinition, final BitmapFont frameFont) {
		this.outer = outer;
		this.inDecorateFileNames = inDecorateFileNames;
		this.inflatedFrame = inflatedFrame;

		this.parentDefinitionIfAvailable = parentDefinitionIfAvailable;
		this.viewport2 = viewport2;
		this.controlFrame = controlFrame;
		this.frameDefinition = frameDefinition;
		this.frameFont = frameFont;

	}

	public void run() {

									// TODO: we should not need to put ourselves in this.outer map 2x, but we do
									// since there are nested inflate calls happening before the general case
									// mapping
									this.outer.nameToFrame.put(frameDefinition.getName(), controlFrame);
									final String controlBackdropKey = frameDefinition.getString("ControlBackdrop");
									final String listBoxScrollBarKey = frameDefinition.getString("TextAreaScrollBar");
									final Float textAreaLineHeight = frameDefinition.getFloat("TextAreaLineHeight");
									if (textAreaLineHeight != null) {
										controlFrame.setLineHeight(this.outer.convertY(viewport2, textAreaLineHeight));
									}
									final Float textAreaLineGap = frameDefinition.getFloat("TextAreaLineGap");
									if (textAreaLineGap != null) {
										controlFrame.setLineGap(this.outer.convertY(viewport2, textAreaLineGap));
									}
									final Float textAreaInset = frameDefinition.getFloat("TextAreaInset");
									if (textAreaInset != null) {
										controlFrame.setInset(this.outer.convertY(viewport2, textAreaInset));
									}
									final Float textAreaMaxLines = frameDefinition.getFloat("TextAreaMaxLines");
									if (textAreaMaxLines != null) {
										controlFrame.setMaxLines(textAreaMaxLines.intValue());
									}

									FontDefinition font = frameDefinition.getFont("FrameFont");
									if ((font == null) && (parentDefinitionIfAvailable != null)) {
										font = parentDefinitionIfAvailable.getFont("FrameFont");
									}
									this.outer.fontParam.size = (int) this.outer.convertY(viewport2,
											(font == null ? (textAreaLineHeight == null ? 0.06f : textAreaLineHeight)
													: font.getFontSize()));
									if (this.outer.fontParam.size == 0) {
										this.outer.fontParam.size = 24;
									}
									frameFont = this.outer.dynamicFontGeneratorHolder
											.getFontGenerator(font == null ? "MasterFont" : font.getFontName())
											.generateFont(this.outer.fontParam);
									controlFrame.setFrameFont(frameFont);
									for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
										if (childDefinition.getName().equals(controlBackdropKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, controlFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											controlFrame.setControlBackdrop(inflatedChild);
										}
										else if (childDefinition.getName().equals(listBoxScrollBarKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, controlFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											controlFrame.setScrollBarFrame((ScrollBarFrame) inflatedChild);
										}
									}
									if (controlFrame.getScrollBarFrame() == null) {
										// TODO this.outer is probably not how this.outer should work
										for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
											if (childDefinition.getFrameType().equals("SCROLLBAR")) {
												final UIFrame inflatedChild = this.outer.inflate(childDefinition, controlFrame, frameDefinition,
														inDecorateFileNames || childDefinition.has("DecorateFileNames"));
												controlFrame.setScrollBarFrame((ScrollBarFrame) inflatedChild);
											}
										}
									}
									inflatedFrame = controlFrame;
	}
}
