package com.etheller.warsmash.viewer5.handlers.w3x.ui;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Blending;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.graphics.glutils.PixmapTextureData;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.AnchorDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.datamodel.TextJustify;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector4Definition;
import com.etheller.warsmash.parsers.fdf.frames.AbstractRenderableFrame;
import com.etheller.warsmash.parsers.fdf.frames.AbstractUIFrame;
import com.etheller.warsmash.parsers.fdf.frames.FilterModeTextureFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueTextButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.SetPoint;
import com.etheller.warsmash.parsers.fdf.frames.SimpleButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.SimpleFrame;
import com.etheller.warsmash.parsers.fdf.frames.SimpleStatusBarFrame;
import com.etheller.warsmash.parsers.fdf.frames.SingleStringFrame;
import com.etheller.warsmash.parsers.fdf.frames.SpriteFrame;
import com.etheller.warsmash.parsers.fdf.frames.SpriteFrame2;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.TextureFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;
import com.etheller.warsmash.parsers.jass.RootFrameListener;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.FastNumberFormat;
import com.etheller.warsmash.util.ImageUtils;
import com.etheller.warsmash.util.RenderMathUtils;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.Bounds;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.ViewerTextureRenderable;
import com.etheller.warsmash.viewer5.gl.Extensions;
import com.etheller.warsmash.viewer5.handlers.mdx.Attachment;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxComplexInstance;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxModel;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxNode;
import com.etheller.warsmash.viewer5.handlers.mdx.ReplaceableIds;
import com.etheller.warsmash.viewer5.handlers.mdx.SequenceLoopMode;
import com.etheller.warsmash.viewer5.handlers.tga.TgaFile;
import com.etheller.warsmash.viewer5.handlers.w3x.AnimationTokens;
import com.etheller.warsmash.viewer5.handlers.w3x.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SecondaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SequenceUtils;
import com.etheller.warsmash.viewer5.handlers.w3x.SplatModel;
import com.etheller.warsmash.viewer5.handlers.w3x.SplatMover;
import com.etheller.warsmash.viewer5.handlers.w3x.TextTag;
import com.etheller.warsmash.viewer5.handlers.w3x.UnitSound;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.CameraPreset;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.CameraRates;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.GameCameraManager;
import com.etheller.warsmash.viewer5.handlers.w3x.camera.PortraitCameraManager;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingFlags;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.Terrain;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderItem;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnitType;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.AbilityDataUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.IconUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.ItemUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.OrderButtonUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.ability.UnitIconUI;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.commandbuttons.CommandButtonListener;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.commandbuttons.CommandCardActivationReceiverPreviewCallback;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CDestructable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CGameplayConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItemType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CPlayerStateListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.QueueItemType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitClassification;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitEnumFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitStateListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUpgradeType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.UpgradeLevel;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWidgetFilterFunction;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityGenericDoNothing;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityMove;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityView;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbilityVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.COrderButton;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.AbstractCAbilityBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityBuildInProgress;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityHumanBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityNagaBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityNeutralBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityNightElfBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityOrcBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.build.CAbilityUndeadBuild;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.cargohold.CAbilityCargoHold;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.combat.CAbilityColdArrows;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.GenericNoIconAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.GenericSingleIconActiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.GenericSingleIconPassiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.harvest.CAbilityReturnResources;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero.CAbilityHero;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.hero.CPrimaryAttribute;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.inventory.CAbilityInventory;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.item.shop.CAbilityNeutralBuilding;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.item.shop.CAbilitySellItems;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.jass.CAbilityJass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityGoldMinable;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.mine.CAbilityOverlayedMine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.nightelf.root.CAbilityRoot;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityQueue;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityRally;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.queue.CAbilityReviveHero;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityPointTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTarget;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.targeting.AbilityTargetVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.upgrade.CAbilityUpgrade;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.ability.AbilityBuilderActiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CAttackType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CDefenseType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CUpgradeClass;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.CodeKeyType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileLine;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttackMissileSplash;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.data.CUnitRace;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.COrder;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.orders.OrderIds;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.pathing.CBuildingPathingType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CAllianceType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerColor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRace;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRaceManagerEntry;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers.CTimer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.JassGameEventsWar3;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.BuildOnBuildingIntersector;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.BooleanAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CWidgetAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.CommandStringErrorKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ExternStringMsgAbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ExternStringMsgTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.MeleeUIAbilityActivationReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.PointAbilityTargetCheckReceiver;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.ResourceType;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.AbstractClickableActionFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.ClickableActionFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.ClickableFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.CommandCardCommandListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.CommandErrorListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.MultiSelectionIconListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.QueueIconListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.CScriptDialog;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.CScriptDialogButton;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.CTimerDialog;
import com.hiveworkshop.rms.parsers.mdlx.MdlxLayerFilterMode2;

public class MeleeUIMainPart2 {
	public int COMMAND_CARD_HEIGHT;
	public int INVENTORY_WIDTH;
	public int COMMAND_CARD_WIDTH;
	public int INVENTORY_HEIGHT;
	public Logger LOGGER;
	public float DEFAULT_INVENTORY_ICON_WIDTH;
	public float DEFAULT_COMMAND_CARD_ICON_WIDTH;
	public int halfSelectionMaxSize;
	public final MeleeUI outer;
	public MeleeUIMainPart2(final MeleeUI outer, final int COMMAND_CARD_HEIGHT, final int INVENTORY_WIDTH, final int COMMAND_CARD_WIDTH, final int INVENTORY_HEIGHT, final Logger LOGGER, final float DEFAULT_INVENTORY_ICON_WIDTH, final float DEFAULT_COMMAND_CARD_ICON_WIDTH, final int halfSelectionMaxSize) {
		this.outer = outer;
		this.halfSelectionMaxSize = halfSelectionMaxSize;

		this.COMMAND_CARD_HEIGHT = COMMAND_CARD_HEIGHT;
		this.INVENTORY_WIDTH = INVENTORY_WIDTH;
		this.COMMAND_CARD_WIDTH = COMMAND_CARD_WIDTH;
		this.INVENTORY_HEIGHT = INVENTORY_HEIGHT;
		this.LOGGER = LOGGER;
		this.DEFAULT_INVENTORY_ICON_WIDTH = DEFAULT_INVENTORY_ICON_WIDTH;
		this.DEFAULT_COMMAND_CARD_ICON_WIDTH = DEFAULT_COMMAND_CARD_ICON_WIDTH;

	}

	public void run() {
for (int i = 0; i < this.outer.cargoUnitFrames.length; i++) {
			this.outer.cargoUnitFrames[i] = new MultiSelectionIcon("SmashMultiSelectUnitIcon", this.outer.smashSimpleInfoPanel,
					this.outer.cargoClickListener, i);
			this.outer.cargoUnitFrames[i].setVisible(false);
			final TextureFrame cargoUnitIconFrameBackdrop = new TextureFrame("SmashCargoUnitIconBackdrop",
					this.outer.cargoUnitFrames[i], false, new Vector4Definition(0, 1, 0, 1));

			final SimpleStatusBarFrame hpBarFrame = new SimpleStatusBarFrame(
					"SmashMultiSelectHpBar" + this.outer.hpBarFrameIndex, this.outer.smashSimpleInfoPanel, true, true, 3.0f);
			hpBarFrame.getBarFrame().setTexture("SimpleHpBarConsole", this.outer.rootFrame);
			hpBarFrame.getBorderFrame().setTexture("Textures\\Black32.blp", this.outer.rootFrame);
			hpBarFrame.setWidth(this.outer.frontQueueIconWidth);
			hpBarFrame.setHeight(this.outer.frontQueueIconWidth * MultiSelectionIcon.HP_BAR_HEIGHT_RATIO);
			hpBarFrame.addSetPoint(new SetPoint(FramePoint.TOP, cargoUnitIconFrameBackdrop, FramePoint.BOTTOM, 0,
					-this.outer.frontQueueIconWidth * MultiSelectionIcon.HP_BAR_SPACING_RATIO));

			final SimpleStatusBarFrame manaBarFrame = new SimpleStatusBarFrame(
					"SmashMultiSelectManaBar" + this.outer.hpBarFrameIndex, this.outer.smashSimpleInfoPanel, true, true, 3.0f);
			manaBarFrame.getBarFrame().setTexture("SimpleManaBarConsole", this.outer.rootFrame);
			manaBarFrame.getBorderFrame().setTexture("Textures\\Black32.blp", this.outer.rootFrame);
			manaBarFrame.setWidth(this.outer.frontQueueIconWidth);
			manaBarFrame.setHeight(this.outer.frontQueueIconWidth * MultiSelectionIcon.HP_BAR_HEIGHT_RATIO);
			manaBarFrame.addSetPoint(new SetPoint(FramePoint.TOP, hpBarFrame, FramePoint.BOTTOM, 0,
					-this.outer.frontQueueIconWidth * MultiSelectionIcon.HP_BAR_SPACING_RATIO));
			manaBarFrame.getBarFrame().setColor(0f, 0f, 1f, 1f);

			this.outer.cargoUnitFrames[i].set(cargoUnitIconFrameBackdrop, hpBarFrame, manaBarFrame);
			cargoUnitIconFrameBackdrop
					.addSetPoint(new SetPoint(FramePoint.CENTER, this.outer.cargoUnitFrames[i], FramePoint.CENTER, 0, 0));
			this.outer.cargoUnitFrames[i]
					.addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.outer.smashSimpleInfoPanel, FramePoint.TOPLEFT,
							(this.outer.frontQueueIconWidth * .0f)
									+ (this.outer.frontQueueIconWidth * 1.20f * (i % halfSelectionMaxSize)),
							(this.outer.frontQueueIconWidth * -.75f)
									- (this.outer.frontQueueIconWidth * 1.5f * (i / halfSelectionMaxSize))));
			this.outer.cargoUnitFrames[i].setWidth(this.outer.frontQueueIconWidth);
			this.outer.cargoUnitFrames[i].setHeight(this.outer.frontQueueIconWidth);
			cargoUnitIconFrameBackdrop.setWidth(this.outer.frontQueueIconWidth);
			cargoUnitIconFrameBackdrop.setHeight(this.outer.frontQueueIconWidth);
			this.outer.smashSimpleInfoPanel.add(this.outer.cargoUnitFrames[i]);

			this.outer.cargoUnitFrames[i].setVisible(false);
		}

		this.outer.smashAttack1IconWrapper = (SimpleFrame) this.outer.rootFrame.createSimpleFrame("SmashSimpleInfoPanelIconDamage",
				this.outer.simpleInfoPanelUnitDetail, 0);
		this.outer.smashAttack1IconWrapper.addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.outer.simpleInfoPanelUnitDetail,
				FramePoint.TOPLEFT, 0, GameUI.convertY(this.outer.uiViewport, -0.040f)));
		this.outer.smashAttack1IconWrapper.setWidth(GameUI.convertX(this.outer.uiViewport, 0.1f));
		this.outer.smashAttack1IconWrapper.setHeight(GameUI.convertY(this.outer.uiViewport, 0.030125f));
		this.outer.attack1Icon = this.outer.rootFrame.createSimpleFrame("SimpleInfoPanelIconDamage", this.outer.smashAttack1IconWrapper,
				0);
		this.outer.attack1IconBackdrop = (TextureFrame) this.outer.rootFrame.getFrameByName("InfoPanelIconBackdrop", 0);
		this.outer.attack1InfoPanelIconValue = (StringFrame) this.outer.rootFrame.getFrameByName("InfoPanelIconValue", 0);
		this.outer.attack1InfoPanelIconLevel = (StringFrame) this.outer.rootFrame.getFrameByName("InfoPanelIconLevel", 0);

		this.outer.smashAttack2IconWrapper = (SimpleFrame) this.outer.rootFrame.createSimpleFrame("SmashSimpleInfoPanelIconDamage",
				this.outer.simpleInfoPanelUnitDetail, 0);
		this.outer.smashAttack2IconWrapper
				.addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.outer.simpleInfoPanelUnitDetail, FramePoint.TOPLEFT,
						GameUI.convertX(this.outer.uiViewport, 0.1f), GameUI.convertY(this.outer.uiViewport, -0.03925f)));
		this.outer.smashAttack2IconWrapper.setWidth(GameUI.convertX(this.outer.uiViewport, 0.1f));
		this.outer.smashAttack2IconWrapper.setHeight(GameUI.convertY(this.outer.uiViewport, 0.030125f));
		this.outer.attack2Icon = this.outer.rootFrame.createSimpleFrame("SimpleInfoPanelIconDamage", this.outer.smashAttack2IconWrapper,
				1);
		this.outer.attack2IconBackdrop = (TextureFrame) this.outer.rootFrame.getFrameByName("InfoPanelIconBackdrop", 1);
		this.outer.attack2InfoPanelIconValue = (StringFrame) this.outer.rootFrame.getFrameByName("InfoPanelIconValue", 1);
		this.outer.attack2InfoPanelIconLevel = (StringFrame) this.outer.rootFrame.getFrameByName("InfoPanelIconLevel", 1);

		this.outer.smashArmorIconWrapper = (SimpleFrame) this.outer.rootFrame.createSimpleFrame("SmashSimpleInfoPanelIconArmor",
				this.outer.simpleInfoPanelUnitDetail, 0);
		this.outer.smashArmorIconWrapper.addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.outer.simpleInfoPanelUnitDetail,
				FramePoint.TOPLEFT, GameUI.convertX(this.outer.uiViewport, 0f), GameUI.convertY(this.outer.uiViewport, -0.0705f)));
		this.outer.smashArmorIconWrapper.setWidth(GameUI.convertX(this.outer.uiViewport, 0.1f));
		this.outer.smashArmorIconWrapper.setHeight(GameUI.convertY(this.outer.uiViewport, 0.030125f));
		this.outer.armorIcon = this.outer.rootFrame.createSimpleFrame("SimpleInfoPanelIconArmor", this.outer.smashArmorIconWrapper, 0);
		this.outer.armorIconBackdrop = (TextureFrame) this.outer.rootFrame.getFrameByName("InfoPanelIconBackdrop", 0);
		this.outer.armorInfoPanelIconValue = (StringFrame) this.outer.rootFrame.getFrameByName("InfoPanelIconValue", 0);
		this.outer.armorInfoPanelIconLevel = (StringFrame) this.outer.rootFrame.getFrameByName("InfoPanelIconLevel", 0);

		this.outer.smashHeroInfoPanelWrapper = (SimpleFrame) this.outer.rootFrame.createSimpleFrame("SmashSimpleInfoPanelIconHero",
				this.outer.simpleInfoPanelUnitDetail, 0);
		this.outer.smashHeroInfoPanelWrapper.addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.outer.simpleInfoPanelUnitDetail,
				FramePoint.TOPLEFT, GameUI.convertX(this.outer.uiViewport, 0.1f), GameUI.convertY(this.outer.uiViewport, -0.037f)));
		this.outer.smashHeroInfoPanelWrapper.setWidth(GameUI.convertX(this.outer.uiViewport, 0.1f));
		this.outer.smashHeroInfoPanelWrapper.setHeight(GameUI.convertY(this.outer.uiViewport, 0.0625f));
		this.outer.heroInfoPanel = this.outer.rootFrame.createSimpleFrame("SimpleInfoPanelIconHero", this.outer.smashHeroInfoPanelWrapper,
				0);
		this.outer.primaryAttributeIcon = (TextureFrame) this.outer.rootFrame.getFrameByName("InfoPanelIconHeroIcon", 0);
		this.outer.strengthValue = (StringFrame) this.outer.rootFrame.getFrameByName("InfoPanelIconHeroStrengthValue", 0);
		this.outer.agilityValue = (StringFrame) this.outer.rootFrame.getFrameByName("InfoPanelIconHeroAgilityValue", 0);
		this.outer.intelligenceValue = (StringFrame) this.outer.rootFrame.getFrameByName("InfoPanelIconHeroIntellectValue", 0);

		this.outer.inventoryBarFrame = (SimpleFrame) this.outer.rootFrame.createSimpleFrame("SmashSimpleInventoryBar",
				this.outer.smashSimpleInfoPanel, 0);
		this.outer.inventoryBarFrame.setWidth(GameUI.convertX(this.outer.uiViewport, 0.079f));
		this.outer.inventoryBarFrame.setHeight(GameUI.convertY(this.outer.uiViewport, 0.115f));
		this.outer.inventoryBarFrame.addSetPoint(new SetPoint(FramePoint.BOTTOMRIGHT, this.outer.consoleUI, FramePoint.BOTTOMLEFT,
				GameUI.convertX(this.outer.uiViewport, 0.591f), GameUI.convertY(this.outer.uiViewport, 0.0f)));

		if (GameUI.DEBUG) {
			final FilterModeTextureFrame placeholderPreview = new FilterModeTextureFrame(null, this.outer.inventoryBarFrame,
					false, null);
			placeholderPreview.setFilterMode(MdlxLayerFilterMode2.ADDALPHA);
			placeholderPreview.setTexture("ReplaceableTextures\\TeamColor\\TeamColor06.blp", this.outer.rootFrame);
			placeholderPreview.setSetAllPoints(true);
			this.outer.inventoryBarFrame.add(placeholderPreview);
		}

		int commandButtonIndex = 0;
		final BitmapFont inventoryNumberOverlayFont = this.outer.rootFrame.generateFont(DEFAULT_INVENTORY_ICON_WIDTH * 0.25f);
		for (int j = 0; j < INVENTORY_HEIGHT; j++) {
			for (int i = 0; i < INVENTORY_WIDTH; i++) {
				final CommandCardIcon commandCardIcon = new CommandCardIcon(
						"SmashInventoryButton_" + commandButtonIndex, this.outer.inventoryBarFrame,
						this.outer.itemCommandCardCommandListener);
				this.outer.inventoryBarFrame.add(commandCardIcon);
				final TextureFrame iconFrame = new TextureFrame("SmashInventoryButton_" + commandButtonIndex + "_Icon",
						this.outer.rootFrame, false, null);
				final TextureFrame numberOverlayFrame = new TextureFrame(
						"SmashCommandButton_" + commandButtonIndex + "_NumberOverlay", this.outer.rootFrame, true, null);
				final SpriteFrame cooldownFrame = (SpriteFrame) this.outer.rootFrame.createFrameByType("SPRITE",
						"SmashInventoryButton_" + commandButtonIndex + "_Cooldown", this.outer.rootFrame, "", 0);
				commandCardIcon.addSetPoint(new SetPoint(FramePoint.TOPLEFT, this.outer.inventoryBarFrame, FramePoint.TOPLEFT,
						GameUI.convertX(this.outer.uiViewport, 0.0037f + (0.04f * i)),
						GameUI.convertY(this.outer.uiViewport, -0.0021f - (0.03815f * j))));
				commandCardIcon.setWidth(GameUI.convertX(this.outer.uiViewport, DEFAULT_INVENTORY_ICON_WIDTH));
				commandCardIcon.setHeight(GameUI.convertY(this.outer.uiViewport, DEFAULT_INVENTORY_ICON_WIDTH));
				iconFrame.addSetPoint(new SetPoint(FramePoint.CENTER, commandCardIcon, FramePoint.CENTER, 0, 0));
				iconFrame.setWidth(GameUI.convertX(this.outer.uiViewport, DEFAULT_INVENTORY_ICON_WIDTH));
				iconFrame.setHeight(GameUI.convertY(this.outer.uiViewport, DEFAULT_INVENTORY_ICON_WIDTH));
				iconFrame.setTexture(ImageUtils.DEFAULT_ICON_PATH, this.outer.rootFrame);
				cooldownFrame.addSetPoint(new SetPoint(FramePoint.CENTER, commandCardIcon, FramePoint.CENTER, 0, 0));
				this.outer.rootFrame.setSpriteFrameModel(cooldownFrame, this.outer.rootFrame.getSkinField("CommandButtonCooldown"));
				cooldownFrame.setWidth(GameUI.convertX(this.outer.uiViewport, DEFAULT_INVENTORY_ICON_WIDTH));
				cooldownFrame.setHeight(GameUI.convertY(this.outer.uiViewport, DEFAULT_INVENTORY_ICON_WIDTH));
				cooldownFrame.setModelScale(DEFAULT_INVENTORY_ICON_WIDTH / DEFAULT_COMMAND_CARD_ICON_WIDTH);

				numberOverlayFrame.addSetPoint(
						new SetPoint(FramePoint.BOTTOMRIGHT, commandCardIcon, FramePoint.BOTTOMRIGHT, 0, 0));
				numberOverlayFrame.setWidth(GameUI.convertX(this.outer.uiViewport, DEFAULT_INVENTORY_ICON_WIDTH) * 0.4f);
				numberOverlayFrame.setHeight(GameUI.convertY(this.outer.uiViewport, DEFAULT_INVENTORY_ICON_WIDTH) * 0.4f);
				numberOverlayFrame.setTexture("CommandButtonNumberOverlay", this.outer.rootFrame);
				final SingleStringFrame numberOverlayStringFrame = new SingleStringFrame(
						"SmashCommandButton_NumberOverlayText", numberOverlayFrame, Color.WHITE, TextJustify.CENTER,
						TextJustify.BOTTOM, inventoryNumberOverlayFont);
				numberOverlayStringFrame.setSetAllPoints(true);

				commandCardIcon.set(iconFrame, null, cooldownFrame, null, numberOverlayFrame, numberOverlayStringFrame);
				this.outer.inventoryIcons[j][i] = commandCardIcon;
				commandCardIcon.clear();
				commandButtonIndex++;
			}
		}
		this.outer.inventoryTitleFrame = this.outer.rootFrame.createStringFrame("SmashInventoryText", this.outer.inventoryBarFrame,
				new Color(0xFCDE12FF), TextJustify.CENTER, TextJustify.MIDDLE, 0.0109f);new MeleeUIMainPart1(this.outer, COMMAND_CARD_WIDTH, LOGGER, COMMAND_CARD_HEIGHT, commandButtonIndex, DEFAULT_COMMAND_CARD_ICON_WIDTH).run();
	}
}
