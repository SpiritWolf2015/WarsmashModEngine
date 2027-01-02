package com.etheller.warsmash.viewer5.handlers.w3x.ui.mapsetup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/** 职责：验证裁判 / 观战槽位在房间 UI 菜单、点击分发与联网分发中的形状。 */
public class ObserverSlotUiContractTest {

	private static final Path UI_ROOT = Path.of("src/com/etheller/warsmash/viewer5/handlers/w3x/ui");
	private static final Path MAP_SETUP = UI_ROOT.resolve("mapsetup");

	@Test
	public void nameMenuHasAnObserverEntry() throws Exception {
		final String text = Files.readString(MAP_SETUP.resolve("PlayerSlotPane.java"));
		assertTrue(text.contains("getDecoratedString(\"OBSERVER\")"), "the name menu must offer an observer entry");
		assertTrue(text.contains("nameMenuItems.get(5).getText()"), "the observer entry must be the sixth item");
		assertTrue(text.contains("player.isObserver()"), "the observer entry must be shown for observer players");
	}

	@Test
	public void menuClickDispatchesTheObserverType() throws Exception {
		final String text = Files.readString(MAP_SETUP.resolve("PlayerSlotPaneAnon202.java"));
		assertTrue(text.contains("intValue() == 5"), "the sixth menu item must be handled");
		assertTrue(text.contains("LobbyPlayerType.OBSERVER"), "the sixth menu item must dispatch the observer type");
		final int handledItems = text.split("intValue\\(\\) == ", -1).length - 1;
		assertEquals(6, handledItems, "the menu must still have exactly six handled items");
	}

	@Test
	public void networkedLobbyMapsTheObserverType() throws Exception {
		final String text = Files.readString(UI_ROOT.resolve("menu/BattleNetUI.java"));
		assertTrue(text.contains("name().equals(\"OBSERVER\")"), "the networked lobby must handle the observer type");
		assertTrue(text.contains("player.setObserver(true)"), "the observer type must mark the config player");
	}

	@Test
	public void refereeSeatIsBroadcastAndRenderedInTheLobby() throws Exception {
		final String pane = Files.readString(MAP_SETUP.resolve("PlayerSlotPane.java"));
		assertTrue(pane.contains("setObserverSeatText"), "the observer seat row must render its own label");
		final String team = Files.readString(MAP_SETUP.resolve("TeamSetupPane.java"));
		assertTrue(team.contains("setObserverSeat"), "the team setup pane must create the observer seat row");
		final String menu = Files.readString(UI_ROOT.resolve("menu/BattleNetUI.java"));
		assertTrue(menu.contains("gameLobbySlotSetObserver"), "the networked lobby must receive observer seat updates");
		final String proto = Files.readString(
				Path.of("../shared/proto/lobby_protocol.proto"));
		assertTrue(proto.contains("LobbyGameLobbySetObserver"), "the observer seat must be a protocol message");
	}

	@Test
	public void configPlayerCarriesTheObserverFlag() throws Exception {
		final String text = Files.readString(
				Path.of("src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/config/CBasePlayer.java"));
		assertTrue(text.contains("public boolean isObserver()"), "the config player must expose the observer flag");
		assertTrue(text.contains("public void setObserver("), "the config player must accept the observer flag");
	}
}
