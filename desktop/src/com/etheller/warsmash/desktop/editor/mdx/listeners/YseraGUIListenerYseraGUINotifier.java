package com.etheller.warsmash.desktop.editor.mdx.listeners;
import static com.etheller.warsmash.desktop.editor.mdx.listeners.YseraGUIListener.*;
import com.etheller.warsmash.util.SubscriberSetNotifier;
import com.hiveworkshop.rms.parsers.mdlx.MdlxModel;

	public class YseraGUIListenerYseraGUINotifier extends SubscriberSetNotifier<YseraGUIListener> implements YseraGUIListener {
	public YseraGUIListenerYseraGUINotifier() {
}


		@Override
		public void openModel(final MdlxModel model) {
			for (final YseraGUIListener listener : set) {
				listener.openModel(model);
			}
		}

		@Override
		public void stateChanged() {
			for (final YseraGUIListener listener : set) {
				listener.stateChanged();
			}
		}

	}
