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

public class GameUIInflatePart2 {
	public FrameDefinition frameDefinition;
	public UIFrame inflatedFrame;
	public Viewport viewport2;
	public boolean inDecorateFileNames;
	public SimpleButtonFrame simpleButtonFrame;
	public final GameUI outer;
	public GameUIInflatePart2(final GameUI outer, final FrameDefinition frameDefinition, final UIFrame inflatedFrame, final Viewport viewport2, final boolean inDecorateFileNames, final SimpleButtonFrame simpleButtonFrame) {
		this.outer = outer;
		this.frameDefinition = frameDefinition;
		this.inflatedFrame = inflatedFrame;
		this.viewport2 = viewport2;
		this.inDecorateFileNames = inDecorateFileNames;
		this.simpleButtonFrame = simpleButtonFrame;

	}

	public void run() {

									// TODO: we should not need to put ourselves in this.outer map 2x, but we do
									// since there are nested inflate calls happening before the general case
									// mapping
									this.outer.nameToFrame.put(frameDefinition.getName(), simpleButtonFrame);
									final StringPairFrameDefinitionField normalTextDefinition = frameDefinition.getStringPair("NormalText");
									final StringPairFrameDefinitionField disabledTextDefinition = frameDefinition
											.getStringPair("DisabledText");
									final StringPairFrameDefinitionField highlightTextDefinition = frameDefinition
											.getStringPair("HighlightText");
									final String normalTextureDefinition = frameDefinition.getString("NormalTexture");
									final String pushedTextureDefinition = frameDefinition.getString("PushedTexture");
									final String disabledTextureDefinition = frameDefinition.getString("DisabledTexture");
									final String useHighlightDefinition = frameDefinition.getString("UseHighlight");

									final boolean decorateFileNamesOnThisFrame = frameDefinition.has("DecorateFileNames")
											|| inDecorateFileNames;
									final UIFrame normalText = this.outer.inflate(this.outer.templates.getFrame(normalTextDefinition.getFirst()),
											simpleButtonFrame, frameDefinition, decorateFileNamesOnThisFrame);
									this.outer.setDecoratedText((StringFrame) normalText, normalTextDefinition.getSecond());
									normalText.setSetAllPoints(true);
									final UIFrame disabledText = this.outer.inflate(this.outer.templates.getFrame(disabledTextDefinition.getFirst()),
											simpleButtonFrame, frameDefinition, decorateFileNamesOnThisFrame);
									this.outer.setDecoratedText((StringFrame) disabledText, disabledTextDefinition.getSecond());
									disabledText.setSetAllPoints(true);
									final UIFrame highlightText = this.outer.inflate(this.outer.templates.getFrame(highlightTextDefinition.getFirst()),
											simpleButtonFrame, frameDefinition, decorateFileNamesOnThisFrame);
									this.outer.setDecoratedText((StringFrame) highlightText, highlightTextDefinition.getSecond());
									highlightText.setSetAllPoints(true);
									final UIFrame normalTexture = this.outer.inflate(this.outer.templates.getFrame(normalTextureDefinition),
											simpleButtonFrame, frameDefinition, decorateFileNamesOnThisFrame);
									normalTexture.setSetAllPoints(true);
									final UIFrame pushedTexture = this.outer.inflate(this.outer.templates.getFrame(pushedTextureDefinition),
											simpleButtonFrame, frameDefinition, decorateFileNamesOnThisFrame);
									pushedTexture.setSetAllPoints(true);
									final UIFrame disabledTexture = this.outer.inflate(this.outer.templates.getFrame(disabledTextureDefinition),
											simpleButtonFrame, frameDefinition, decorateFileNamesOnThisFrame);
									disabledTexture.setSetAllPoints(true);
									final UIFrame useHighlight = this.outer.inflate(this.outer.templates.getFrame(useHighlightDefinition), simpleButtonFrame,
											frameDefinition, decorateFileNamesOnThisFrame);
									useHighlight.setSetAllPoints(true);
									simpleButtonFrame.setButtonText(normalText);
									simpleButtonFrame.setDisabledText(disabledText);
									simpleButtonFrame.setHighlightText(highlightText);
									simpleButtonFrame.setControlBackdrop(normalTexture);
									simpleButtonFrame.setControlDisabledBackdrop(disabledTexture);
									simpleButtonFrame.setControlMouseOverHighlight(useHighlight);
									simpleButtonFrame.setControlPushedBackdrop(pushedTexture);

									final Vector2Definition pushedTextOffset = frameDefinition.getVector2("ButtonPushedTextOffset");
									if (pushedTextOffset != null) {
										final UIFrame pushedNormalText = this.outer.inflate(this.outer.templates.getFrame(normalTextDefinition.getFirst()),
												simpleButtonFrame, frameDefinition, decorateFileNamesOnThisFrame);
										this.outer.setDecoratedText((StringFrame) pushedNormalText, normalTextDefinition.getSecond());
										final UIFrame pushedHighlightText = this.outer.inflate(
												this.outer.templates.getFrame(highlightTextDefinition.getFirst()), simpleButtonFrame,
												frameDefinition, decorateFileNamesOnThisFrame);
										this.outer.setDecoratedText((StringFrame) pushedHighlightText, highlightTextDefinition.getSecond());
										pushedNormalText.addSetPoint(new SetPoint(FramePoint.TOPLEFT, simpleButtonFrame, FramePoint.TOPLEFT,
												GameUI.convertX(viewport2, pushedTextOffset.getX()),
												GameUI.convertY(viewport2, pushedTextOffset.getY())));
										pushedNormalText.addSetPoint(new SetPoint(FramePoint.BOTTOMRIGHT, simpleButtonFrame,
												FramePoint.BOTTOMRIGHT, GameUI.convertX(viewport2, pushedTextOffset.getX()),
												GameUI.convertY(viewport2, pushedTextOffset.getY())));
										pushedHighlightText.addSetPoint(new SetPoint(FramePoint.TOPLEFT, simpleButtonFrame,
												FramePoint.TOPLEFT, GameUI.convertX(viewport2, pushedTextOffset.getX()),
												GameUI.convertY(viewport2, pushedTextOffset.getY())));
										pushedHighlightText.addSetPoint(new SetPoint(FramePoint.BOTTOMRIGHT, simpleButtonFrame,
												FramePoint.BOTTOMRIGHT, GameUI.convertX(viewport2, pushedTextOffset.getX()),
												GameUI.convertY(viewport2, pushedTextOffset.getY())));
										simpleButtonFrame.setPushedText(pushedNormalText);
										simpleButtonFrame.setPushedHighlightText(pushedHighlightText);
									}
									else {
										simpleButtonFrame.setPushedText(normalText);
										simpleButtonFrame.setPushedHighlightText(highlightText);
									}

									inflatedFrame = simpleButtonFrame;
	}
}
