package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import com.etheller.warsmash.viewer5.handlers.w3x.UnitSound;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.UiSoundLookup;

public class MeleeUIUiSoundLookup implements UiSoundLookup {
	private final MeleeUI meleeUI;

	public MeleeUIUiSoundLookup(final MeleeUI meleeUI) {
		this.meleeUI = meleeUI;
	}

	@Override
	public UnitSound getSound(final String commandStringErrorKey) {
		return this.meleeUI.getUiSoundForError(commandStringErrorKey);
	}
}
