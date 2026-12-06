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

public class GameUIInflatePart1 {
	public FrameDefinition frameDefinition;
	public FrameDefinition parentDefinitionIfAvailable;
	public Viewport viewport2;
	public UIFrame parent;
	public BitmapFont frameFont;
	public UIFrame inflatedFrame;
	public final GameUI outer;
	public GameUIInflatePart1(final GameUI outer, final FrameDefinition frameDefinition, final FrameDefinition parentDefinitionIfAvailable, final Viewport viewport2, final UIFrame parent, final BitmapFont frameFont, final UIFrame inflatedFrame) {
		this.outer = outer;
		this.frameDefinition = frameDefinition;
		this.parentDefinitionIfAvailable = parentDefinitionIfAvailable;
		this.viewport2 = viewport2;
		this.parent = parent;
		this.frameFont = frameFont;
		this.inflatedFrame = inflatedFrame;

	}

	public void run() {

									TextJustify justifyH = frameDefinition.getTextJustify("FontJustificationH");
									if (justifyH == null) {
										justifyH = TextJustify.LEFT;
									}
									TextJustify justifyV = frameDefinition.getTextJustify("FontJustificationV");
									if (justifyV == null) {
										justifyV = TextJustify.MIDDLE;
									}
									for (final SetPointDefinition setPoint : frameDefinition.getSetPoints()) {
										if (((setPoint.getMyPoint() == FramePoint.TOP) && (setPoint.getOtherPoint() == FramePoint.TOP))
												|| ((setPoint.getMyPoint() == FramePoint.BOTTOM)
														&& (setPoint.getOtherPoint() == FramePoint.BOTTOM))) {
											justifyH = TextJustify.CENTER;
										}
									}

									String fontFlagsString = frameDefinition.getString("FontFlags");
									if (fontFlagsString == null) {
										fontFlagsString = "";
									}
									final EnumSet<FontFlags> fontFlags = FontFlags.parseFontFlags(fontFlagsString);

									Color fontColor;
									final Vector4Definition fontColorDefinition = frameDefinition.getVector4("FontColor");
									if (fontColorDefinition == null) {
										fontColor = Color.WHITE;
									}
									else {
										fontColor = new Color(fontColorDefinition.getX(), fontColorDefinition.getY(),
												fontColorDefinition.getZ(), fontColorDefinition.getW());
									}

									Color fontHighlightColor;
									final Vector4Definition fontHighlightColorDefinition = frameDefinition.getVector4("FontHighlightColor");
									if (fontHighlightColorDefinition == null) {
										fontHighlightColor = null;
									}
									else {
										fontHighlightColor = new Color(fontHighlightColorDefinition.getX(),
												fontHighlightColorDefinition.getY(), fontHighlightColorDefinition.getZ(),
												fontHighlightColorDefinition.getW());
									}

									Color fontDisabledColor;
									final Vector4Definition fontDisabledColorDefinition = frameDefinition.getVector4("FontDisabledColor");
									if (fontDisabledColorDefinition == null) {
										fontDisabledColor = null;
									}
									else {
										fontDisabledColor = new Color(fontDisabledColorDefinition.getX(),
												fontDisabledColorDefinition.getY(), fontDisabledColorDefinition.getZ(),
												fontDisabledColorDefinition.getW());
									}

									Color fontShadowColor;
									final Vector4Definition fontShadowColorDefinition = frameDefinition.getVector4("FontShadowColor");
									if (fontShadowColorDefinition == null) {
										fontShadowColor = null;
									}
									else {
										fontShadowColor = new Color(fontShadowColorDefinition.getX(), fontShadowColorDefinition.getY(),
												fontShadowColorDefinition.getZ(), fontShadowColorDefinition.getW());
									}
									FontDefinition font = frameDefinition.getFont("FrameFont");
									if ((font == null) && (parentDefinitionIfAvailable != null)) {
										font = parentDefinitionIfAvailable.getFont("FrameFont");
									}
									final Float height = frameDefinition.getFloat("Height");
									this.outer.fontParam.size = (int) this.outer.convertY(viewport2,
											(font == null ? (height == null ? 0.06f : height) : font.getFontSize()));
									if (this.outer.fontParam.size == 0) {
										this.outer.fontParam.size = 24;
									}
									if (font == null) {
										frameFont = this.outer.font;
									}
									else {
										frameFont = this.outer.dynamicFontGeneratorHolder.getFontGenerator(font.getFontName())
												.generateFont(this.outer.fontParam);
									}
									String textString = frameDefinition.getName();
									String text = frameDefinition.getString("Text");
									if (text != null) {
										final String decoratedString = this.outer.templates.getDecoratedString(text);
										if (decoratedString != text) {
											text = decoratedString;
										}
										textString = text;
									}
									final StringFrame stringFrame = new StringFrame(frameDefinition.getName(), parent, fontColor, justifyH,
											justifyV, frameFont, textString, fontHighlightColor, fontDisabledColor);
									if (fontFlags.contains(FontFlags.PASSWORDFIELD)) {
										stringFrame.setPasswordField(true);
									}
									if (fontShadowColor != null) {
										final Vector2Definition shadowOffset = frameDefinition.getVector2("FontShadowOffset");
										stringFrame.setFontShadowColor(fontShadowColor);
										stringFrame.setFontShadowOffsetX(this.outer.convertX(viewport2, shadowOffset.getX()));
										stringFrame.setFontShadowOffsetY(this.outer.convertY(viewport2, shadowOffset.getY()));
									}
									inflatedFrame = stringFrame;
	}
}
