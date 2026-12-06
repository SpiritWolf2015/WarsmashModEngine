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

public final class GameUI extends AbstractUIFrame implements UIFrame {
	private static final Logger LOGGER = LogManager.getLogger(GameUI.class);

	private static final boolean SHOW_BLACKNESS_BEHIND_DIALOGS = false;
	public static final boolean DEBUG = false;
	public static final boolean DEBUG_LOG = false;
	private static final boolean PIN_FAIL_IS_FATAL = false;
	private final DataSource dataSource;
	 final Element skin;
	 final Viewport viewport;
	private final Scene uiScene;
	private final AbstractMdxModelViewer modelViewer;
	private final int racialCommandIndex;
	 final FrameTemplateEnvironment templates;
	private final Map<String, Texture> pathToTexture = new HashMap<>();
	private boolean autoPosition = true;
	private final FontGeneratorHolder fontGenerator;
	 final FreeTypeFontParameter fontParam;
	 final Map<String, UIFrame> nameToFrame = new HashMap<>();
	private final Viewport fdfCoordinateResolutionDummyViewport;
	private final DataTable skinData;
	private final Element errorStrings;
	private final GlyphLayout glyphLayout;
	private WTS mapStrings;
	 final BitmapFont font;
	private final BitmapFont font20;
	 final DynamicFontGeneratorHolder dynamicFontGeneratorHolder;
	private final List<FocusableFrame> focusableFrames = new ArrayList<>();

	public GameUI(final DataSource dataSource, final GameSkin skin, final Viewport viewport, final Scene uiScene,
			final AbstractMdxModelViewer modelViewer, final int racialCommandIndex, final WTS mapStrings) {
		super("GameUI", null);
		this.dataSource = dataSource;
		this.skin = skin.getSkin();
		this.viewport = viewport;
		this.uiScene = uiScene;
		this.modelViewer = modelViewer;
		this.racialCommandIndex = racialCommandIndex;
		if (viewport instanceof ExtendViewport) {
			this.renderBounds.set(0, 0, ((ExtendViewport) viewport).getMinWorldWidth(),
					((ExtendViewport) viewport).getMinWorldHeight());
		}
		else {
			this.renderBounds.set(0, 0, viewport.getWorldWidth(), viewport.getWorldHeight());
		}
		this.templates = new FrameTemplateEnvironment();

		this.dynamicFontGeneratorHolder = new DynamicFontGeneratorHolder(this.modelViewer.dataSource, this.skin);
		this.fontGenerator = this.dynamicFontGeneratorHolder.getFontGenerator("MasterFont");
		final FreeTypeFontParameter fontParam = new FreeTypeFontParameter();
		fontParam.size = 32;
		this.font = this.fontGenerator.generateFont(fontParam);
		fontParam.size = 20;
		this.font20 = this.fontGenerator.generateFont(fontParam);
		this.fontParam = new FreeTypeFontParameter();
		this.fdfCoordinateResolutionDummyViewport = new FitViewport(0.8f, 0.6f);
		this.skinData = skin.getSkinsTable();
		this.errorStrings = this.skinData.get("Errors");
		this.glyphLayout = new GlyphLayout();
		this.mapStrings = mapStrings;
	}

	public static GameSkin loadSkin(final DataSource dataSource, final String skin) {
		final DataTable skinsTable = new DataTable(StringBundle.EMPTY);
		try (InputStream stream = dataSource.getResourceAsStream("UI\\war3skins.txt")) {
			skinsTable.readTXT(stream, true);
			try (InputStream miscDataTxtStream = dataSource.getResourceAsStream("Units\\CommandFunc.txt")) {
				skinsTable.readTXT(miscDataTxtStream, true);
			}
			try (InputStream miscDataTxtStream = dataSource.getResourceAsStream("Units\\CommandStrings.txt")) {
				skinsTable.readTXT(miscDataTxtStream, true);
			}
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
		// TODO eliminate duplicate read of skin TXT!!
		if (dataSource.has("war3mapSkin.txt")) {
			try (InputStream miscDataTxtStream = dataSource.getResourceAsStream("war3mapSkin.txt")) {
				skinsTable.readTXT(miscDataTxtStream, true);
			}
			catch (final IOException e) {
				throw new RuntimeException(e);
			}
		}
//		final Element main = skinsTable.get("Main");
//		final String skinsField = main.getField("Skins");
//		final String[] skins = skinsField.split(",");
		final Element defaultSkin = skinsTable.get("Default");
		final Element userSkin = skinsTable.get(skin);
		final Element customSkin = skinsTable.get("CustomSkin");
		for (final String key : defaultSkin.keySet()) {
			if (!userSkin.hasField(key)) {
				userSkin.setField(key, defaultSkin.getField(key));
			}
		}
		if (customSkin != null) {
			for (final String key : customSkin.keySet()) {
				userSkin.setField(key, customSkin.getField(key));
			}
		}
		return new GameSkin(userSkin, skinsTable);
	}

	public static GameSkin loadSkin(final DataSource dataSource, final int skinIndex) {
		final DataTable skinsTable = new DataTable(StringBundle.EMPTY);
		try (InputStream stream = dataSource.getResourceAsStream("UI\\war3skins.txt")) {
			skinsTable.readTXT(stream, true);
		}
		catch (final IOException e) {
			throw new RuntimeException(e);
		}
		// TODO eliminate duplicate read of skin TXT!!
		if (dataSource.has("war3mapSkin.txt")) {
			try (InputStream miscDataTxtStream = dataSource.getResourceAsStream("war3mapSkin.txt")) {
				skinsTable.readTXT(miscDataTxtStream, true);
			}
			catch (final IOException e) {
				throw new RuntimeException(e);
			}
		}
		final Element main = skinsTable.get("Main");
		final String skinsField = main.getField("Skins");
		final String[] skins = skinsField.split(",");
		final Element defaultSkin = skinsTable.get("Default");
		final Element userSkin;
		if ((skinIndex >= 0) && (skinIndex < skins.length)) {
			userSkin = skinsTable.get(skins[skinIndex]);
		}
		else {
			userSkin = new Element("UserSkin", skinsTable);
		}
		final Element customSkin = skinsTable.get("CustomSkin");
		for (final String key : defaultSkin.keySet()) {
			if (!userSkin.hasField(key)) {
				userSkin.setField(key, defaultSkin.getField(key));
			}
		}
		if (customSkin != null) {
			for (final String key : customSkin.keySet()) {
				userSkin.setField(key, customSkin.getField(key));
			}
		}
		return new GameSkin(userSkin, skinsTable);
	}

	public void loadTOCFile(final String tocFilePath) throws IOException {
		final DataSourceFDFParserBuilder dataSourceFDFParserBuilder = new DataSourceFDFParserBuilder(this.dataSource);
		final FrameDefinitionVisitor fdfVisitor = new FrameDefinitionVisitor(this.templates,
				dataSourceFDFParserBuilder);
		LOGGER.error("Loading TOC file: " + tocFilePath);
		try (BufferedReader reader = new BufferedReader(
				new InputStreamReader(this.dataSource.getResourceAsStream(tocFilePath)))) {
			String line;
			int tocLines = 0;
			while ((line = reader.readLine()) != null) {
				final FDFParser firstFileParser = dataSourceFDFParserBuilder.build(line);
				fdfVisitor.visit(firstFileParser.program());
				tocLines++;
			}
			LOGGER.info("TOC file loaded " + tocLines + " lines");
		}
	}

	public boolean hasSkinField(final String file) {
		return (file != null) && this.skin.hasField(file);
	}

	public String getSkinField(String file) {
		if (file == null) {
			throw new NullPointerException("file is null");
		}
		if (this.skin.hasField(file)) {
			file = this.skin.getField(file);
		}
		else {
			final String fieldVersioned = file + "_V" + WarsmashConstants.GAME_VERSION;
			if (this.skin.hasField(fieldVersioned)) {
				file = this.skin.getField(fieldVersioned);
			}
			else {
				throw new IllegalStateException("Decorated file name lookup not available: " + file);
			}
		}
		return file;
	}

	public String trySkinField(String file) {
		if (file == null) {
			throw new NullPointerException("file is null");
		}
		if (this.skin.hasField(file)) {
			file = this.skin.getField(file);
		}
		else {
			final String fieldVersioned = file + "_V" + WarsmashConstants.GAME_VERSION;
			if (this.skin.hasField(fieldVersioned)) {
				file = this.skin.getField(fieldVersioned);
			}
		}
		return file;
	}

	public DataTable getSkinData() {
		return this.skinData;
	}

	public UIFrame createFrame(final String name, final UIFrame owner, final int priority, final int createContext) {
		final FrameDefinition frameDefinition = this.templates.getFrame(name);
		final UIFrame inflatedFrame = inflate(frameDefinition, owner, null, frameDefinition.has("DecorateFileNames"));
		if (owner == this) {
			add(inflatedFrame);
		}
		return inflatedFrame;
	}

	public UIFrame createSimpleFrame(final String name, final UIFrame owner, final int createContext) {
		final FrameDefinition frameDefinition = this.templates.getFrame(name);
		if (frameDefinition == null) {
			final SimpleFrame simpleFrame = new SimpleFrame(name, owner);
			if (owner instanceof AbstractUIFrame) {
				((AbstractUIFrame) owner).add(simpleFrame);
			}
			else {
				add(simpleFrame);
			}
			return simpleFrame;
		}
		else if (frameDefinition.getFrameClass() == FrameClass.Frame) {
			final UIFrame inflated = inflate(frameDefinition, owner, null, frameDefinition.has("DecorateFileNames"));
			if (owner instanceof AbstractUIFrame) {
				((AbstractUIFrame) owner).add(inflated);
			}
			else {
				add(inflated);
			}
			return inflated;
		}
		return null;
	}

	public TextureFrame createTextureFrame(final String name, final UIFrame parent, final boolean decorateFileNames,
			final Vector4Definition texCoord) {
		final TextureFrame textureFrame = new TextureFrame(name, parent, decorateFileNames, texCoord);
		this.nameToFrame.put(name, textureFrame);
		add(textureFrame);
		checkInternalMappingSize();
		return textureFrame;
	}

	public TextureFrame createTextureFrame(final String name, final UIFrame parent, final boolean decorateFileNames,
			final Vector4Definition texCoord, final MdlxLayerFilterMode2 filterMode) {
		final FilterModeTextureFrame textureFrame = new FilterModeTextureFrame(name, parent, decorateFileNames,
				texCoord);
		textureFrame.setFilterMode(filterMode);
		this.nameToFrame.put(name, textureFrame);
		add(textureFrame);
		checkInternalMappingSize();
		return textureFrame;
	}

	public StringFrame createStringFrame(final String name, final UIFrame parent, final Color color,
			final TextJustify justifyH, final TextJustify justifyV, final float fdfFontSize) {
		return createStringFrame(name, parent, color, null, justifyH, justifyV, fdfFontSize);
	}

	public StringFrame createStringFrame(final String name, final UIFrame parent, final Color color,
			final Color highlightColor, final TextJustify justifyH, final TextJustify justifyV,
			final float fdfFontSize) {
		final BitmapFont frameFont = generateFont(fdfFontSize);
		final StringFrame stringFrame = new StringFrame(name, parent, color, justifyH, justifyV, frameFont, name,
				highlightColor, null);
		this.nameToFrame.put(name, stringFrame);
		add(stringFrame);
		checkInternalMappingSize();
		return stringFrame;
	}

	@Override
	public void remove(UIFrame childFrame) {
		this.nameToFrame.remove(childFrame.getName());
		super.remove(childFrame);
	}

	public BitmapFont generateFont(final float fdfFontSize) {
		this.fontParam.size = (int) convertY(this.viewport, fdfFontSize);
		if (this.fontParam.size == 0) {
			this.fontParam.size = 128;
		}
		final BitmapFont frameFont = this.fontGenerator.generateFont(this.fontParam);
		return frameFont;
	}

	public UIFrame inflate(final FrameDefinition frameDefinition, final UIFrame parent,
			final FrameDefinition parentDefinitionIfAvailable, final boolean inDecorateFileNames) {
		UIFrame inflatedFrame = null;
		BitmapFont frameFont = null;
		Viewport viewport2 = this.viewport;
				{
			final Object _sw2 = frameDefinition.getFrameClass();
			final boolean _swMatched2 = ((((Enum<?>) _sw2).name().equals("Frame"))) || ((((Enum<?>) _sw2).name().equals("Layer"))) || ((((Enum<?>) _sw2).name().equals("String"))) || ((((Enum<?>) _sw2).name().equals("Texture")));
			do {
				if (((((Enum<?>) _sw2).name().equals("Frame")))) {

								if ("SIMPLEFRAME".equals(frameDefinition.getFrameType())) {
									final SimpleFrame simpleFrame = new SimpleFrame(frameDefinition.getName(), parent);
									// TODO: we should not need to put ourselves in this map 2x, but we do
									// since there are nested inflate calls happening before the general case
									// mapping
									this.nameToFrame.put(frameDefinition.getName(), simpleFrame);
									for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
										simpleFrame.add(inflate(childDefinition, simpleFrame, frameDefinition,
												inDecorateFileNames || childDefinition.has("DecorateFileNames")));
									}
									inflatedFrame = simpleFrame;
								}
								else if ("SIMPLESTATUSBAR".equals(frameDefinition.getFrameType())) {
									final boolean decorateFileNames = frameDefinition.has("DecorateFileNames")
											|| ((parentDefinitionIfAvailable != null)
													&& parentDefinitionIfAvailable.has("DecorateFileNames"));
									final SimpleStatusBarFrame simpleStatusBarFrame = new SimpleStatusBarFrame(frameDefinition.getName(),
											parent, decorateFileNames, false, 0.0f);
									for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
										simpleStatusBarFrame.add(inflate(childDefinition, simpleStatusBarFrame, frameDefinition,
												inDecorateFileNames || childDefinition.has("DecorateFileNames")));
									}
									final String barTexture = frameDefinition.getString("BarTexture");
									if (barTexture != null) {
										simpleStatusBarFrame.getBarFrame().setTexture(barTexture, this);
										simpleStatusBarFrame.getBorderFrame().setTexture(barTexture + "Border", this);
									}
									inflatedFrame = simpleStatusBarFrame;
								}
								else if ("SCROLLBAR".equals(frameDefinition.getFrameType())
										|| "SLIDER".equals(frameDefinition.getFrameType())) {
									final boolean vertical = frameDefinition.has("SliderLayoutVertical");new GameUIInflatePart6(this, parentDefinitionIfAvailable, vertical, parent, inDecorateFileNames, frameDefinition).run();
								}
								else if ("SPRITE".equals(frameDefinition.getFrameType())) {
									if (frameDefinition.getName().endsWith("Portrait")) {
										final SpriteFrame2 spriteFrame = new SpriteFrame2(frameDefinition.getName(), parent, viewport2,
												this.modelViewer);new GameUIInflatePart19(this, inDecorateFileNames, spriteFrame, frameDefinition, inflatedFrame, viewport2).run();
									}
									else {
										final SpriteFrame spriteFrame = new SpriteFrame(frameDefinition.getName(), parent, this.uiScene,
												viewport2);new GameUIInflatePart20(this, inDecorateFileNames, spriteFrame, frameDefinition, inflatedFrame, viewport2).run();
									}
								}
								else if ("FRAME".equals(frameDefinition.getFrameType())) {
									final SimpleFrame simpleFrame = new SimpleFrame(frameDefinition.getName(), parent);
									// TODO: we should not need to put ourselves in this map 2x, but we do
									// since there are nested inflate calls happening before the general case
									// mapping
									this.nameToFrame.put(frameDefinition.getName(), simpleFrame);
									for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
										simpleFrame.add(inflate(childDefinition, simpleFrame, frameDefinition,
												inDecorateFileNames || childDefinition.has("DecorateFileNames")));
									}
									inflatedFrame = simpleFrame;
								}
								else if ("DIALOG".equals(frameDefinition.getFrameType())) {
									final SimpleFrame simpleFrame = new SimpleFrame(frameDefinition.getName(), parent);new GameUIInflatePart18(this, simpleFrame, inDecorateFileNames, SHOW_BLACKNESS_BEHIND_DIALOGS, frameDefinition, inflatedFrame, parent).run();
								}
								else if ("TEXT".equals(frameDefinition.getFrameType())) {
									final Float textLength = frameDefinition.getFloat("TextLength");new GameUIInflatePart1(this, frameDefinition, parentDefinitionIfAvailable, viewport2, parent, frameFont, inflatedFrame).run();
								}
								else if ("GLUETEXTBUTTON".equals(frameDefinition.getFrameType())) {
									// ButtonText & ControlBackdrop
									final GlueTextButtonFrame glueButtonFrame = new GlueTextButtonFrame(frameDefinition.getName(), parent);new GameUIInflatePart8(this, glueButtonFrame, frameDefinition, inDecorateFileNames, inflatedFrame).run();
								}
								else if ("POPUPMENU".equals(frameDefinition.getFrameType())) {
									// ButtonText & ControlBackdrop
									final PopupMenuFrame glueButtonFrame = new PopupMenuFrame(frameDefinition.getName(), parent);new GameUIInflatePart3(this, inDecorateFileNames, frameDefinition, glueButtonFrame).run();
								}
								else if ("SIMPLEBUTTON".equals(frameDefinition.getFrameType())) {
									// ButtonText & ControlBackdrop
									final SimpleButtonFrame simpleButtonFrame = new SimpleButtonFrame(frameDefinition.getName(), parent);new GameUIInflatePart2(this, frameDefinition, inflatedFrame, viewport2, inDecorateFileNames, simpleButtonFrame).run();
								}
								else if ("GLUEBUTTON".equals(frameDefinition.getFrameType())) {
									// ButtonText & ControlBackdrop
									final GlueButtonFrame glueButtonFrame = new GlueButtonFrame(frameDefinition.getName(), parent);new GameUIInflatePart11(this, inDecorateFileNames, frameDefinition, glueButtonFrame, inflatedFrame).run();
								}
								else if ("BUTTON".equals(frameDefinition.getFrameType())) {
									// ButtonText & ControlBackdrop
									final GlueButtonFrame glueButtonFrame = new GlueButtonFrame(frameDefinition.getName(), parent);new GameUIInflatePart14(this, glueButtonFrame, frameDefinition, inDecorateFileNames).run();
								}
								else if ("CHECKBOX".equals(frameDefinition.getFrameType())
										|| "GLUECHECKBOX".equals(frameDefinition.getFrameType())) {
									// ButtonText & ControlBackdrop
									final CheckBoxFrame glueButtonFrame = new CheckBoxFrame(frameDefinition.getName(), parent);new GameUIInflatePart10(this, glueButtonFrame, inflatedFrame, inDecorateFileNames, frameDefinition).run();
								}
								else if ("TEXTBUTTON".equals(frameDefinition.getFrameType())) {
									// ButtonText & ControlBackdrop
									final TextButtonFrame glueButtonFrame = new TextButtonFrame(frameDefinition.getName(), parent);new GameUIInflatePart9(this, glueButtonFrame, frameDefinition, inflatedFrame, inDecorateFileNames).run();
								}
								else if ("EDITBOX".equals(frameDefinition.getFrameType())) {
									final float editBorderSize = convertX(viewport2, frameDefinition.getFloat("EditBorderSize"));new GameUIInflatePart15(this, parent, editBorderSize, frameDefinition, inDecorateFileNames).run();
								}
								else if ("SLASHCHATBOX".equals(frameDefinition.getFrameType())) {
									final float editBorderSize = convertX(viewport2, frameDefinition.getFloat("EditBorderSize"));new GameUIInflatePart16(this, editBorderSize, inDecorateFileNames, inflatedFrame, frameDefinition, parent).run();
								}
								else if ("CONTROL".equals(frameDefinition.getFrameType())) {
									final ControlFrame controlFrame = new ControlFrame(frameDefinition.getName(), parent);
									// TODO: we should not need to put ourselves in this map 2x, but we do
									// since there are nested inflate calls happening before the general case
									// mapping
									this.nameToFrame.put(frameDefinition.getName(), controlFrame);
									final String controlBackdropKey = frameDefinition.getString("ControlBackdrop");
									for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
										if (childDefinition.getName().equals(controlBackdropKey)) {
											final UIFrame inflatedChild = inflate(childDefinition, controlFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											controlFrame.setControlBackdrop(inflatedChild);
										}
									}
									inflatedFrame = controlFrame;
								}
								else if ("LISTBOX".equals(frameDefinition.getFrameType())) {
									// TODO advanced components here
									final ListBoxFrame controlFrame = new ListBoxFrame(frameDefinition.getName(), parent, viewport2,
											this.dataSource);new GameUIInflatePart17(this, inDecorateFileNames, frameDefinition, viewport2, inflatedFrame, controlFrame).run();
								}
								else if ("TEXTAREA".equals(frameDefinition.getFrameType())) {
									// TODO advanced components here
									final TextAreaFrame controlFrame = new TextAreaFrame(frameDefinition.getName(), parent, viewport2);new GameUIInflatePart5(this, parentDefinitionIfAvailable, viewport2, controlFrame, frameDefinition, frameFont).run();
								}
								else if ("MENU".equals(frameDefinition.getFrameType())) {
									// TODO advanced components here
									final MenuFrame controlFrame = new MenuFrame(frameDefinition.getName(), parent);new GameUIInflatePart4(this, frameFont, parentDefinitionIfAvailable, viewport2, frameDefinition, controlFrame, inflatedFrame, inDecorateFileNames).run();
								}
								else if ("HIGHLIGHT".equals(frameDefinition.getFrameType())) {
									final String highlightType = frameDefinition.getString("HighlightType");
									if (!"FILETEXTURE".equals(highlightType)) {
										throw new IllegalStateException(
												"Our engine does not know how to handle a non-FILETEXTURE highlight");
									}
									final String highlightAlphaFile = frameDefinition.getString("HighlightAlphaFile");
									final String highlightAlphaMode = frameDefinition.getString("HighlightAlphaMode");
									final FilterModeTextureFrame textureFrame = new FilterModeTextureFrame(frameDefinition.getName(),
											parent, inDecorateFileNames || frameDefinition.has("DecorateFileNames"), null);
									textureFrame.setTexture(highlightAlphaFile, this);
									if ("ADD".equals(highlightAlphaMode)) {
										textureFrame.setFilterMode(MdlxLayerFilterMode2.ADDALPHA);
									}
									else if ("BLEND".equals(highlightAlphaMode)) {
										textureFrame.setFilterMode(MdlxLayerFilterMode2.BLEND);
									}
									return textureFrame;
								}
								else if ("BACKDROP".equals(frameDefinition.getFrameType())) {
									final boolean tileBackground = frameDefinition.has("BackdropTileBackground");new GameUIInflatePart7(this, viewport2, inflatedFrame, parent, LOGGER, tileBackground, DEBUG_LOG, frameDefinition, inDecorateFileNames).run();
								}
								break;

				}
				if (((((Enum<?>) _sw2).name().equals("Frame"))) || ((((Enum<?>) _sw2).name().equals("Layer")))) {

								final SimpleFrame simpleFrame = new SimpleFrame(frameDefinition.getName(), parent);
								simpleFrame.setSetAllPoints(true);
								this.nameToFrame.put(frameDefinition.getName(), simpleFrame);
								for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
									simpleFrame.add(inflate(childDefinition, simpleFrame, frameDefinition,
											inDecorateFileNames || childDefinition.has("DecorateFileNames")));
								}
								inflatedFrame = simpleFrame;
								break;

				}
				if (((((Enum<?>) _sw2).name().equals("Frame"))) || ((((Enum<?>) _sw2).name().equals("Layer"))) || ((((Enum<?>) _sw2).name().equals("String")))) {

								final Float textLength = frameDefinition.getFloat("TextLength");final GameUIInflatePart12 _s45e = new GameUIInflatePart12(this, frameFont, parent, inflatedFrame, viewport2, frameDefinition);
_s45e.run();
if (_s45e.s45Broken) { break; }


				}
				if (((((Enum<?>) _sw2).name().equals("Frame"))) || ((((Enum<?>) _sw2).name().equals("Layer"))) || ((((Enum<?>) _sw2).name().equals("String"))) || ((((Enum<?>) _sw2).name().equals("Texture")))) {

								final String file = frameDefinition.getString("File");final GameUIInflatePart21 _s45e = new GameUIInflatePart21(this, inDecorateFileNames, frameDefinition, inflatedFrame, file, parent);
_s45e.run();
if (_s45e.s45Broken) { break; }


				}
				if (((((Enum<?>) _sw2).name().equals("Frame"))) || ((((Enum<?>) _sw2).name().equals("Layer"))) || ((((Enum<?>) _sw2).name().equals("String"))) || ((((Enum<?>) _sw2).name().equals("Texture"))) || !_swMatched2) {

								break;

				}
			} while (false);
		}
		if (inflatedFrame != null) {
			if (frameDefinition.has("SetAllPoints")) {
				inflatedFrame.setSetAllPoints(true);
			}
			if ((inflatedFrame instanceof FocusableFrame) && (frameDefinition.get("TabFocusNext") != null)) {
				this.focusableFrames.add((FocusableFrame) inflatedFrame);
			}
			Float width = frameDefinition.getFloat("Width");new GameUIInflatePart13(this, frameFont, PIN_FAIL_IS_FATAL, frameDefinition, LOGGER, viewport2, width, inflatedFrame).run();
		}
		else {
			// TODO in production throw some kind of exception here
		}
		checkInternalMappingSize();
		return inflatedFrame;
	}

	public void setSpriteFrameModel(final SpriteFrame2 spriteFrame, final String backgroundArt) {
		final MdxModel model = War3MapViewer.loadModelMdx(this.modelViewer.dataSource, this.modelViewer, backgroundArt,
				this.modelViewer.mapPathSolver, this.modelViewer.solverParams);
		spriteFrame.setModel(model);
	}

	public void setSpriteFrameModel(final SpriteFrame spriteFrame, final String backgroundArt) {
		final MdxModel model = War3MapViewer.loadModelMdx(this.modelViewer.dataSource, this.modelViewer, backgroundArt,
				this.modelViewer.mapPathSolver, this.modelViewer.solverParams);
		spriteFrame.setModel(model);
	}

	public UIFrame createFrameByType(final String typeName, final String name, final UIFrame owner,
			final String inherits, final int createContext) {
		// TODO idk what inherits is doing yet, and I didn't implement createContext yet
		// even though it looked like just mapping/indexing on int
		final FrameDefinition baseTemplateDef = this.templates.getFrame(name);
		final FrameDefinition frameDefinition = new FrameDefinition(FrameClass.Frame, typeName, name);
		if (baseTemplateDef != null) {
			frameDefinition.inheritFrom(baseTemplateDef, "WITHCHILDREN".equals(inherits));
		}
		final UIFrame inflatedFrame = inflate(frameDefinition, owner, null, frameDefinition.has("DecorateFileNames"));
		if (this == owner) {
			add(inflatedFrame);
		}
		return inflatedFrame;
	}

	public UIFrame getFrameByName(final String name, final int createContext) {
		return this.nameToFrame.get(name);
	}

	public static float convertX(final Viewport viewport, final float fdfX) {
		if (viewport instanceof ExtendViewport) {
			return (fdfX / 0.8f) * ((ExtendViewport) viewport).getMinWorldWidth();
		}
		return (fdfX / 0.8f) * viewport.getWorldWidth();
	}

	public static float convertY(final Viewport viewport, final float fdfY) {
		if (viewport instanceof ExtendViewport) {
			return (fdfY / 0.6f) * ((ExtendViewport) viewport).getMinWorldHeight();
		}
		return (fdfY / 0.6f) * viewport.getWorldHeight();
	}

	public static float unconvertX(final Viewport viewport, final float nonFdfX) {
		if (viewport instanceof ExtendViewport) {
			return (nonFdfX / ((ExtendViewport) viewport).getMinWorldWidth()) * 0.8f;
		}
		return (nonFdfX / viewport.getWorldWidth()) * 0.8f;
	}

	public static float unconvertY(final Viewport viewport, final float nonFdfY) {
		if (viewport instanceof ExtendViewport) {
			return (nonFdfY / ((ExtendViewport) viewport).getMinWorldHeight()) * 0.6f;
		}
		return (nonFdfY / viewport.getWorldHeight()) * 0.6f;
	}

	public Texture loadTexture(String path) {
		Texture texture = this.pathToTexture.get(path);
		if (texture == null) {
			final String originalPath = path;
			final int lastDotIndex = path.lastIndexOf('.');
			if (lastDotIndex == -1) {
				path = path + ".blp";
			}
			else {
				path = path.substring(0, lastDotIndex) + ".blp";
			}
			try {
				texture = ImageUtils.getAnyExtensionTexture(this.dataSource, path);
				this.pathToTexture.put(path, texture);
				this.pathToTexture.put(originalPath, texture);
			}
			catch (final Exception exc) {
			}
		}
		return texture;
	}

	@Override
	public final void positionBounds(final GameUI gameUI, final Viewport viewport) {
		innerPositionBounds(this, viewport);
	}

	@Override
	protected void internalRender(final SpriteBatch batch, final BitmapFont baseFont, final GlyphLayout glyphLayout) {
		super.internalRender(batch, baseFont, glyphLayout);
	}

	@Override
	public void add(final UIFrame childFrame) {
		super.add(childFrame);
		this.nameToFrame.put(childFrame.getName(), childFrame);
		checkInternalMappingSize();
	}

	public void checkInternalMappingSize() {
//		System.out.println("nameToFrame.size(): " + this.nameToFrame.size());
	}

	public Scene getUiScene() {
		return this.uiScene;
	}

	public FrameTemplateEnvironment getTemplates() {
		return this.templates;
	}

	public String getErrorString(final String key) {
		final String errorString = this.errorStrings.getField(key, this.racialCommandIndex);
		return getTrigStr(errorString);
	}

	public String getTrigStr(String errorString) {
		if (errorString.startsWith("TRIGSTR_")) {
			errorString = this.mapStrings.get(Integer.parseInt(errorString.substring(8)));
		}
		return errorString;
	}

	public GlyphLayout getGlyphLayout() {
		return this.glyphLayout;
	}

	public void setText(final StringFrame stringFrame, final String text) {
		stringFrame.setText(text, this, this.viewport);
	}

	public void setDecoratedText(final StringFrame stringFrame, final String text) {
		stringFrame.setText(this.templates.getDecoratedString(text), this, this.viewport);
	}

	public BitmapFont getFont() {
		return this.font;
	}

	public BitmapFont getFont20() {
		return this.font20;
	}

	public FontGeneratorHolder getFontGenerator() {
		return this.fontGenerator;
	}

	public void dispose() {
		this.dynamicFontGeneratorHolder.dispose();
	}

	public FocusableFrame getNextFocusFrame() {
		// TODO to support tabbing thru menus and stuff, we will have to implement this
		return null;
	}

	public void setMapStrings(final WTS mapStrings) {
		this.mapStrings = mapStrings;
	}

	public List<FocusableFrame> getFocusableFrames() {
		return this.focusableFrames;
	}

	public void setAutoPosition(boolean autoPosition) {
		this.autoPosition = autoPosition;
	}

	public boolean isAutoPosition() {
		return this.autoPosition;
	}
}
