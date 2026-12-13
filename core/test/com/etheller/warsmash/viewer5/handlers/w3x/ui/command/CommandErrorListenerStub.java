package com.etheller.warsmash.viewer5.handlers.w3x.ui.command;

import com.etheller.warsmash.util.War3ID;

/** 职责：为逻辑层自动玩一局测试记录界面错误而不触碰音频与 UI。 */
public class CommandErrorListenerStub implements CommandErrorListener {
	private int errorCount;

	public int getErrorCount() {
		return this.errorCount;
	}

	@Override
	public void showInterfaceError(final int playerIndex, final String message) {
		this.errorCount++;
	}

	@Override
	public void showCommandErrorWithoutSound(final int playerIndex, final String message) {
		this.errorCount++;
	}

	@Override
	public void showUpgradeCompleteAlert(final int playerIndex, final War3ID queuedRawcode, final int level) {
		this.errorCount++;
	}
}
