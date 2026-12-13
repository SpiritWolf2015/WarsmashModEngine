package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import com.etheller.warsmash.parsers.fdf.frames.SimpleFrame;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;

public class MeleeUICreateScriptDialogPart2 {public StringFrame scriptDialogTextFrame;
	public SimpleFrame scriptDialog;
	public final MeleeUI outer;
	public MeleeUICreateScriptDialogPart2(final MeleeUI outer, final SimpleFrame scriptDialog) {
		this.outer = outer;
		this.scriptDialog = scriptDialog;

	}

	public void run() {
final MeleeUICreateScriptDialogPart1 _s45h = new MeleeUICreateScriptDialogPart1(this.outer, scriptDialog);
_s45h.run();
scriptDialogTextFrame = _s45h.scriptDialogTextFrame;
	}
}
