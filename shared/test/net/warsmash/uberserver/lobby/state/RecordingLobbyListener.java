package net.warsmash.uberserver.lobby.state;
// 职责：记录大厅快照回调次数的具名测试监听器。

import net.warsmash.uberserver.lobby.LobbyListener;
import net.warsmash.uberserver.lobby.LobbyRace;
import net.warsmash.uberserver.lobby.UserSlotSetting;

public class RecordingLobbyListener implements LobbyListener {
	private int eventCount;

	public int getEventCount() {
		return this.eventCount;
	}

	@Override
	public void addUserPlayer(final int slotIndex, final String playerName) {
		this.eventCount++;
	}

	@Override
	public void moveUserPlayer(final String playerName, final int oldSlotIndex, final int newSlotIndex) {
		this.eventCount++;
	}

	@Override
	public void setUserSlotSetting(final int slotIndex, final UserSlotSetting userSlotSetting) {
		this.eventCount++;
	}

	@Override
	public void setRace(final int slotIndex, final LobbyRace race) {
		this.eventCount++;
	}

	@Override
	public void setTeam(final int slotIndex, final int teamIndex) {
		this.eventCount++;
	}

	@Override
	public void setColor(final int slotIndex, final int colorIndex) {
		this.eventCount++;
	}

	@Override
	public void setHandicap(final int slotIndex, final int handicapIndex) {
		this.eventCount++;
	}
}
