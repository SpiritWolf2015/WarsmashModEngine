package com.etheller.warsmash.viewer5.handlers.w3x.ui.dialog;

import java.util.ArrayList;
import java.util.List;
import com.etheller.interpreter.ast.scope.trigger.RemovableTriggerEvent;
import com.etheller.interpreter.ast.scope.trigger.Trigger;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.frames.GlueTextButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.jass.scope.CommonTriggerExecutionScope;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.JassGameEventsWar3;

public class CScriptDialogButtonAnon1301 extends RemovableTriggerEvent {
	private final CScriptDialogButton outer;
	private final Trigger trigger;

	public CScriptDialogButtonAnon1301(final CScriptDialogButton outer, final Trigger trigger) {
		super(trigger);
		this.outer = outer;
		this.trigger = trigger;
	}

			@Override
			public void remove() {
				this.outer.eventTriggers.remove(this.trigger);
			}
		}
