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

public class CScriptDialogButtonAnon901 implements Runnable {
	private final CScriptDialogButton outer;
	private final CScriptDialog dialog;

	public CScriptDialogButtonAnon901(final CScriptDialogButton outer, final CScriptDialog dialog) {
		this.outer = outer;
		this.dialog = dialog;
	}

			@Override
			public void run() {
				for (final Trigger trigger : this.outer.eventTriggers) {
					final CommonTriggerExecutionScope scope = CommonTriggerExecutionScope.triggerDialogScope(
							JassGameEventsWar3.EVENT_DIALOG_BUTTON_CLICK, trigger, this.dialog, this.outer);
					this.dialog.getGlobalScope().queueTrigger(null, null, trigger, scope, scope);
				}
				this.dialog.onButtonClick(this.outer);
			}
		}
