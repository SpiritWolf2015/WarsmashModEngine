package com.etheller.warsmash.viewer5.handlers.w3x.ui;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.CRC32C;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.IntIntMap;
import com.badlogic.gdx.utils.Timer;
import com.badlogic.gdx.utils.Timer.Task;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.SingleModelScreen;
import com.etheller.warsmash.WarsmashGdxMapScreen;
import com.etheller.warsmash.WarsmashGdxMenuScreen;
import com.etheller.warsmash.WarsmashGdxMultiScreenGame;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.networking.GameTurnManager;
import com.etheller.warsmash.networking.WarsmashClient;
import com.etheller.warsmash.networking.WarsmashClientSendingOrderListener;
import com.etheller.warsmash.networking.WarsmashClientWriter;
import com.etheller.warsmash.parsers.fdf.GameSkin;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.datamodel.AnchorDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.datamodel.TextJustify;
import com.etheller.warsmash.parsers.fdf.frames.EditBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.GlueTextButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.ListBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.ListBoxFrameListBoxSelelectionListener;
import com.etheller.warsmash.parsers.fdf.frames.SetPoint;
import com.etheller.warsmash.parsers.fdf.frames.SimpleFrame;
import com.etheller.warsmash.parsers.fdf.frames.SpriteFrame;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;
import com.etheller.warsmash.parsers.jass.Jass2;
import com.etheller.warsmash.parsers.jass.RootFrameListener;
import com.etheller.warsmash.parsers.w3x.War3Map;
import com.etheller.warsmash.parsers.w3x.objectdata.Warcraft3MapObjectData;
import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3i;
import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3iFlags;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.WTS;
import com.etheller.warsmash.util.DataSourceFileHandle;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.util.WorldEditStrings;
import com.etheller.warsmash.viewer5.FogSettings;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.PrimaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.SequenceUtils;
import com.etheller.warsmash.viewer5.handlers.w3x.UnitSound;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewerMapLoader;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.ai.AIDifficulty;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.CBasePlayer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CMapControl;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderExecutor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderListener;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerUnitOrderListenerDelaying;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRace;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRaceManagerEntry;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CRacePreference;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CPlayerSlotState;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.ClickableFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.command.FocusableFrame;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog.DialogWar3;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.CurrentNetGameMapLookup;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.CurrentNetGameMapLookupFile;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.CurrentNetGameMapLookupPath;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.MapInfoPane;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.MapListContainer;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.PlayerSlotPaneListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup.TeamSetupPane;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUI;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.BattleNetUIActionListener;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.CampaignMenuData;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.CampaignMenuUI;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.menu.CampaignMission;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.sound.KeyedSounds;
import net.warsmash.map.NetMapDownloader;
import net.warsmash.uberserver.AccountCreationFailureReason;
import net.warsmash.uberserver.ChannelServerMessageType;
import net.warsmash.uberserver.GameCreationFailureReason;
import net.warsmash.uberserver.GamingNetwork;
import net.warsmash.uberserver.GamingNetworkConnection;
import net.warsmash.uberserver.GamingNetworkServerToClientListener;
import net.warsmash.uberserver.HandshakeDeniedReason;
import net.warsmash.uberserver.HostedGameVisibility;
import net.warsmash.uberserver.JoinGameFailureReason;
import net.warsmash.uberserver.LobbyGameSpeed;
import net.warsmash.uberserver.LobbyPlayerType;
import net.warsmash.uberserver.LoginFailureReason;
import net.warsmash.uberserver.ServerErrorMessageType;

public class MenuUIUpdatePart21 {
	public boolean s45Broken;
	public boolean s45Continued;
	public Object _sw121;
	public boolean _swMatched121;
	public final MenuUI outer;
	public MenuUIUpdatePart21(final MenuUI outer, final Object _sw121, final boolean _swMatched121) {
		this.outer = outer;
		this._sw121 = _sw121;
		this._swMatched121 = _swMatched121;

	}

	public void run() {

				do {
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("MainMenu Birth");new MenuUIUpdatePart6(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU")))) {

										this.outer.setMainMenuVisible(true);new MenuUIUpdatePart16(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("Death");new MenuUIUpdatePart7(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2")))) {

										this.outer.menuScreen.alternateModelToBattlenet();new MenuUIUpdatePart17(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN")))) {

										this.outer.menuScreen.unAlternateModelBackToNormal();new MenuUIUpdatePart18(this.outer).run();
										// no break

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("Birth");new MenuUIUpdatePart19(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("BattleNetWelcome Birth");new MenuUIUpdatePart8(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("BattleNetWelcome Stand");new MenuUIUpdatePart10(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("BattleNetCustom Birth");new MenuUIUpdatePart20(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU")))) {

										this.outer.battleNetUI.showCustomGameMenu();
										this.outer.glueSpriteLayerTopLeft.setSequence("BattleNetCustom Stand");
										this.outer.glueSpriteLayerTopRight.setSequence("BattleNetCustom Stand");
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("BattleNetCustomCreate Birth");
										this.outer.glueSpriteLayerTopRight.setSequence("BattleNetCustomCreate Birth");
										this.outer.menuState = MenuState.BATTLE_NET_CREATE_CUSTOM_GAME_MENU;
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU")))) {

										this.outer.battleNetUI.showCustomGameCreateMenu();
										this.outer.glueSpriteLayerTopLeft.setSequence("BattleNetCustomCreate Stand");
										this.outer.glueSpriteLayerTopRight.setSequence("BattleNetCustomCreate Stand");
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("BattleNetChannel Birth");
										this.outer.glueSpriteLayerTopRight.setSequence("BattleNetChannel Birth");
										this.outer.menuState = MenuState.BATTLE_NET_CHANNEL_MENU;
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU")))) {

										this.outer.battleNetUI.showChannelMenu();
										this.outer.glueSpriteLayerTopLeft.setSequence("BattleNetChannel Stand");
										this.outer.glueSpriteLayerTopRight.setSequence("BattleNetChannel Stand");
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE")))) {

										this.outer.glueSpriteLayerCenter.setVisible(true);
										this.outer.glueSpriteLayerCenter.setSequence("Birth");

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("BattleNetChatRoom Birth");
										this.outer.glueSpriteLayerTopRight.setSequence("BattleNetChatRoom Birth");
										this.outer.menuState = MenuState.BATTLE_NET_CHAT_CHANNEL;
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL")))) {

										this.outer.battleNetUI.showChatChannel();
										this.outer.glueSpriteLayerTopLeft.setSequence("BattleNetChatRoom Stand");
										this.outer.glueSpriteLayerTopRight.setSequence("BattleNetChatRoom Stand");
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("MultiplayerPreGameChat Birth");
										this.outer.glueSpriteLayerTopRight.setSequence("MultiplayerPreGameChat Birth");
										this.outer.menuState = MenuState.BATTLE_NET_CUSTOM_GAME_LOBBY;
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY")))) {

										this.outer.battleNetUI.showCustomGameLobby();
										this.outer.glueSpriteLayerTopLeft.setSequence("MultiplayerPreGameChat Stand");
										this.outer.glueSpriteLayerTopRight.setSequence("MultiplayerPreGameChat Stand");
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("SinglePlayer Birth");
										this.outer.glueSpriteLayerTopRight.setSequence("SinglePlayer Birth");
										this.outer.menuState = MenuState.SINGLE_PLAYER;
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP")))) {

										if ((this.outer.beginGameInformation != null) && (this.outer.beginGameInformation.sessionToken != 0)) {
											this.outer.menuState = MenuState.BATTLE_NET_CUSTOM_GAME_LOBBY;
										}
										else {
											this.outer.menuState = MenuState.SINGLE_PLAYER;
										}
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("Birth");new MenuUIUpdatePart5(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER")))) {

										this.outer.singlePlayerMenu.setVisible(true);new MenuUIUpdatePart11(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_SKIRMISH")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("SinglePlayerSkirmish Birth");
										this.outer.glueSpriteLayerTopRight.setSequence("SinglePlayerSkirmish Birth");
										this.outer.menuState = MenuState.SINGLE_PLAYER_SKIRMISH;
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_SKIRMISH")))) {

										this.outer.skirmish.setVisible(true);new MenuUIUpdatePart12(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("Death");new MenuUIUpdatePart9(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN_PART2")))) {
						 {
										final String currentCampaignBackgroundModel = this.outer.getCurrentBackgroundModel();new MenuUIUpdatePart3(this.outer, currentCampaignBackgroundModel).run();
										this.s45Broken = true; return;
									}

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN_PART2"))) || ((((Enum<?>) _sw121).name().equals("CAMPAIGN")))) {

										this.outer.campaignMenu.setVisible(true);new MenuUIUpdatePart13(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN_PART2"))) || ((((Enum<?>) _sw121).name().equals("CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MISSION_SELECT")))) {
						 {
										final String currentCampaignBackgroundModel = this.outer.getCurrentBackgroundModel();final MenuUIUpdatePart4 _s45e = new MenuUIUpdatePart4(this.outer, currentCampaignBackgroundModel);
_s45e.run();
if (_s45e.s45Broken) { this.s45Broken = true; return; }

									}

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN_PART2"))) || ((((Enum<?>) _sw121).name().equals("CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MISSION_SELECT"))) || ((((Enum<?>) _sw121).name().equals("MISSION_SELECT")))) {

										this.outer.campaignMenu.setVisible(true);new MenuUIUpdatePart14(this.outer).run();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN_PART2"))) || ((((Enum<?>) _sw121).name().equals("CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MISSION_SELECT"))) || ((((Enum<?>) _sw121).name().equals("MISSION_SELECT"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_PROFILE")))) {

										this.outer.glueSpriteLayerTopLeft.setSequence("RealmSelection Birth");
										this.outer.menuState = MenuState.SINGLE_PLAYER_PROFILE;
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN_PART2"))) || ((((Enum<?>) _sw121).name().equals("CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MISSION_SELECT"))) || ((((Enum<?>) _sw121).name().equals("MISSION_SELECT"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_PROFILE"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_PROFILE")))) {

										this.outer.profilePanel.setVisible(true);
										this.outer.setSinglePlayerButtonsEnabled(true);
										this.outer.glueSpriteLayerTopLeft.setSequence("RealmSelection Stand");
										// TODO the below should probably be some generic focusing thing when we enter a
										// new view?
										if ((this.outer.newProfileEditBox != null) && this.outer.newProfileEditBox.isFocusable()) {
											this.outer.setFocusFrame(this.outer.newProfileEditBox);
										}
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN_PART2"))) || ((((Enum<?>) _sw121).name().equals("CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MISSION_SELECT"))) || ((((Enum<?>) _sw121).name().equals("MISSION_SELECT"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_PROFILE"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_PROFILE"))) || ((((Enum<?>) _sw121).name().equals("QUITTING")))) {

										Gdx.app.exit();
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN_PART2"))) || ((((Enum<?>) _sw121).name().equals("CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MISSION_SELECT"))) || ((((Enum<?>) _sw121).name().equals("MISSION_SELECT"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_PROFILE"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_PROFILE"))) || ((((Enum<?>) _sw121).name().equals("QUITTING"))) || ((((Enum<?>) _sw121).name().equals("RESTARTING")))) {

										this.outer.screenManager
												.setScreen(new WarsmashGdxMenuScreen(this.outer.warsmashIni, this.outer.screenManager));
										this.s45Broken = true; return;

					}
					if (((((Enum<?>) _sw121).name().equals("GOING_TO_MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("MAIN_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_LOGIN_PART2"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET_FROM_LOGGED_IN"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_BATTLE_NET"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_WELCOME"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CREATE_CUSTOM_GAME_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHANNEL_MENU"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL_FROM_OUTSIDE"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CHAT_CHANNEL"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("BATTLE_NET_CUSTOM_GAME_LOBBY"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MAP"))) || ((((Enum<?>) _sw121).name().equals("LEAVING_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_SKIRMISH"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_CAMPAIGN_PART2"))) || ((((Enum<?>) _sw121).name().equals("CAMPAIGN"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_MISSION_SELECT"))) || ((((Enum<?>) _sw121).name().equals("MISSION_SELECT"))) || ((((Enum<?>) _sw121).name().equals("GOING_TO_SINGLE_PLAYER_PROFILE"))) || ((((Enum<?>) _sw121).name().equals("SINGLE_PLAYER_PROFILE"))) || ((((Enum<?>) _sw121).name().equals("QUITTING"))) || ((((Enum<?>) _sw121).name().equals("RESTARTING"))) || !_swMatched121) {

										this.s45Broken = true; return;

					}
				} while (false);
	}
}
