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

public class GameUIInflatePart16 {
	public float editBorderSize;
	public boolean inDecorateFileNames;
	public UIFrame inflatedFrame;
	public FrameDefinition frameDefinition;
	public UIFrame parent;
	public final GameUI outer;
	public GameUIInflatePart16(final GameUI outer, final float editBorderSize, final boolean inDecorateFileNames, final UIFrame inflatedFrame, final FrameDefinition frameDefinition, final UIFrame parent) {
		this.outer = outer;
		this.editBorderSize = editBorderSize;
		this.inDecorateFileNames = inDecorateFileNames;
		this.inflatedFrame = inflatedFrame;
		this.frameDefinition = frameDefinition;
		this.parent = parent;

	}

	public void run() {

									final Vector4Definition editCursorColorDefinition = frameDefinition.getVector4("EditCursorColor");
									Color editCursorColor;
									if (editCursorColorDefinition == null) {
										editCursorColor = Color.WHITE;
									}
									else {
										editCursorColor = new Color(editCursorColorDefinition.getX(), editCursorColorDefinition.getY(),
												editCursorColorDefinition.getZ(), editCursorColorDefinition.getW());
									}
									final EditBoxFrame editBoxFrame = new EditBoxFrame(frameDefinition.getName(), parent, editBorderSize,
											editCursorColor);
									// TODO: we should not need to put ourselves in this.outer map 2x, but we do
									// since there are nested inflate calls happening before the general case
									// mapping
									this.outer.nameToFrame.put(frameDefinition.getName(), editBoxFrame);
									final String controlBackdropKey = frameDefinition.getString("ControlBackdrop");
									for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
										if (childDefinition.getName().equals(controlBackdropKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, editBoxFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											editBoxFrame.setControlBackdrop(inflatedChild);
										}
									}

									// TODO this.outer is probably the only case where the this.outer.inflate() call is hardcoding a
									// template by name, in the future probably this.outer should not hardcode by name
									final FrameDefinition battleNetEditBoxTextTemplate = this.outer.templates
											.getFrame("BattleNetEditBoxTextTemplate");
									final UIFrame inflatedChild = this.outer.inflate(battleNetEditBoxTextTemplate, editBoxFrame, frameDefinition,
											inDecorateFileNames || battleNetEditBoxTextTemplate.has("DecorateFileNames"));
									final StringFrame editTextFrame = (StringFrame) inflatedChild;
									inflatedChild.setSetAllPoints(true, editBorderSize);
									editBoxFrame.setEditTextFrame(editTextFrame);
									this.outer.setText(editTextFrame, "");

									inflatedFrame = editBoxFrame;
	}
}
