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

public class GameUIInflatePart6 {
	public FrameDefinition parentDefinitionIfAvailable;
	public boolean vertical;
	public UIFrame parent;
	public boolean inDecorateFileNames;
	public FrameDefinition frameDefinition;
	public Viewport viewport2;
	public UIFrame inflatedFrame;
	public final GameUI outer;
	public GameUIInflatePart6(final GameUI outer, final FrameDefinition parentDefinitionIfAvailable, final boolean vertical, final UIFrame parent, final boolean inDecorateFileNames, final FrameDefinition frameDefinition) {
		this.outer = outer;
		this.viewport2 = viewport2;
		this.inflatedFrame = inflatedFrame;

		this.parentDefinitionIfAvailable = parentDefinitionIfAvailable;
		this.vertical = vertical;
		this.parent = parent;
		this.inDecorateFileNames = inDecorateFileNames;
		this.frameDefinition = frameDefinition;

	}

	public void run() {

									final boolean horizontal = frameDefinition.has("SliderLayoutHorizontal");

									final boolean decorateFileNames = frameDefinition.has("DecorateFileNames")
											|| ((parentDefinitionIfAvailable != null)
													&& parentDefinitionIfAvailable.has("DecorateFileNames"));
									final ScrollBarFrame scrollBarFrame = new ScrollBarFrame(frameDefinition.getName(), parent, vertical);

									final Float sliderMinValue = frameDefinition.getFloat("SliderMinValue");
									if (sliderMinValue != null) {
										scrollBarFrame.setMinValue(sliderMinValue.intValue());
									}
									final Float sliderMaxValue = frameDefinition.getFloat("SliderMaxValue");
									if (sliderMaxValue != null) {
										scrollBarFrame.setMaxValue(sliderMaxValue.intValue());
									}
									final Float sliderStepSize = frameDefinition.getFloat("SliderStepSize");
									if (sliderStepSize != null) {
										scrollBarFrame.setStepSize(sliderStepSize.intValue());
									}

									final String controlBackdropKey = frameDefinition.getString("ControlBackdrop");
									final String incButtonFrameKey = frameDefinition.getString("ScrollBarIncButtonFrame");
									final String decButtonFrameKey = frameDefinition.getString("ScrollBarDecButtonFrame");
									final String thumbButtonFrameKey = frameDefinition.getString("SliderThumbButtonFrame");
									for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
										if (childDefinition.getName().equals(controlBackdropKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, scrollBarFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											scrollBarFrame.setControlBackdrop(inflatedChild);
										}
										else if (childDefinition.getName().equals(incButtonFrameKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, scrollBarFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.addSetPoint(new SetPoint(FramePoint.TOP, scrollBarFrame, FramePoint.TOP, 0, 0));
											scrollBarFrame.setIncButtonFrame(inflatedChild);
										}
										else if (childDefinition.getName().equals(decButtonFrameKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, scrollBarFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild
													.addSetPoint(new SetPoint(FramePoint.BOTTOM, scrollBarFrame, FramePoint.BOTTOM, 0, 0));
											scrollBarFrame.setDecButtonFrame(inflatedChild);
										}
										else if (childDefinition.getName().equals(thumbButtonFrameKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, scrollBarFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											scrollBarFrame.setThumbButtonFrame(inflatedChild);
											scrollBarFrame.setValue(this.outer, viewport2, 50);
										}
									}
									final Float sliderInitialValue = frameDefinition.getFloat("SliderInitialValue");
									if (sliderInitialValue != null) {
										scrollBarFrame.setValue(this.outer, viewport2, sliderInitialValue.intValue());
									}
									inflatedFrame = scrollBarFrame;
	}
}
