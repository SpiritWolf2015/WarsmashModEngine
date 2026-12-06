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

public class GameUIInflatePart3 {
	public boolean inDecorateFileNames;
	public FrameDefinition frameDefinition;
	public PopupMenuFrame glueButtonFrame;
	public UIFrame inflatedFrame;
	public Viewport viewport2;
	public final GameUI outer;
	public GameUIInflatePart3(final GameUI outer, final boolean inDecorateFileNames, final FrameDefinition frameDefinition, final PopupMenuFrame glueButtonFrame) {
		this.outer = outer;
		this.inflatedFrame = inflatedFrame;
		this.viewport2 = viewport2;

		this.inDecorateFileNames = inDecorateFileNames;
		this.frameDefinition = frameDefinition;
		this.glueButtonFrame = glueButtonFrame;

	}

	public void run() {

									// TODO: we should not need to put ourselves in this.outer map 2x, but we do
									// since there are nested inflate calls happening before the general case
									// mapping
									this.outer.nameToFrame.put(frameDefinition.getName(), glueButtonFrame);

									final Float popupButtonInset = frameDefinition.getFloat("PopupButtonInset");
									final String controlBackdropKey = frameDefinition.getString("ControlBackdrop");
									final String controlPushedBackdropKey = frameDefinition.getString("ControlPushedBackdrop");
									final String controlDisabledBackdropKey = frameDefinition.getString("ControlDisabledBackdrop");
									final String controlMouseOverHighlightKey = frameDefinition.getString("ControlMouseOverHighlight");
									final String buttonTextKey = frameDefinition.getString("PopupTitleFrame");
									final String popupArrowFrameKey = frameDefinition.getString("PopupArrowFrame");
									final String popupMenuFrameKey = frameDefinition.getString("PopupMenuFrame");
									for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
										if (childDefinition.getName().equals(controlBackdropKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											glueButtonFrame.setControlBackdrop(inflatedChild);
										}
										else if (childDefinition.getName().equals(controlPushedBackdropKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											glueButtonFrame.setControlPushedBackdrop(inflatedChild);
										}
										else if (childDefinition.getName().equals(controlDisabledBackdropKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											glueButtonFrame.setControlDisabledBackdrop(inflatedChild);
										}
										else if (childDefinition.getName().equals(controlMouseOverHighlightKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											glueButtonFrame.setControlMouseOverHighlight(inflatedChild);
										}
										else if (childDefinition.getName().equals(buttonTextKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.addSetPoint(new SetPoint(FramePoint.LEFT, glueButtonFrame, FramePoint.LEFT,
													this.outer.convertX(viewport2, popupButtonInset), 0));
											glueButtonFrame.setButtonText(inflatedChild);
										}
										else if (childDefinition.getName().equals(popupArrowFrameKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.addSetPoint(new SetPoint(FramePoint.RIGHT, glueButtonFrame, FramePoint.RIGHT,
													this.outer.convertX(viewport2, -popupButtonInset), 0));
											glueButtonFrame.setPopupArrowFrame(inflatedChild);
										}
										else if (childDefinition.getName().equals(popupMenuFrameKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											this.outer.add(inflatedChild);
											inflatedChild.addSetPoint(
													new SetPoint(FramePoint.TOPLEFT, glueButtonFrame, FramePoint.BOTTOMLEFT, 0, 0));
											inflatedChild.addSetPoint(
													new SetPoint(FramePoint.TOPRIGHT, glueButtonFrame, FramePoint.BOTTOMRIGHT, 0, 0));
											if (inflatedChild instanceof MenuFrame) {
												((MenuFrame) inflatedChild).setOnClick(new GameUIAnon201(this.outer, glueButtonFrame));
											}
											glueButtonFrame.setPopupMenuFrame(inflatedChild);
										}
									}
									final String controlStyleString = frameDefinition.getString("ControlStyle");
									if (controlStyleString != null) {
										final EnumSet<ControlStyle> controlStyle = ControlStyle.parseControlStyle(controlStyleString);
										if (controlStyle.contains(ControlStyle.AUTOTRACK)
												&& controlStyle.contains(ControlStyle.HIGHLIGHTONMOUSEOVER)) {
											glueButtonFrame.setHighlightOnMouseOver(true);
										}
									}
									inflatedFrame = glueButtonFrame;
	}
}
