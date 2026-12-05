package com.etheller.warsmash.viewer5.handlers.w3x.simulation;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.CPlayerStateListener.*;

import com.etheller.warsmash.util.SubscriberSetNotifier;

	public  final class CPlayerStateNotifier extends SubscriberSetNotifier<CPlayerStateListener>
			implements CPlayerStateListener {
		@Override
		public void goldChanged() {
			for (final CPlayerStateListener listener : set) {
				listener.goldChanged();
			}
		}

		@Override
		public void lumberChanged() {
			for (final CPlayerStateListener listener : set) {
				listener.lumberChanged();
			}
		}

		@Override
		public void foodChanged() {
			for (final CPlayerStateListener listener : set) {
				listener.foodChanged();
			}
		}

		@Override
		public void upkeepChanged() {
			for (final CPlayerStateListener listener : set) {
				listener.upkeepChanged();
			}
		}

		@Override
		public void heroDeath() {
			for (final CPlayerStateListener listener : set) {
				listener.heroDeath();
			}
		}

		@Override
		public void heroTokensChanged() {
			for (final CPlayerStateListener listener : set) {
				listener.heroTokensChanged();
			}
		}
	}
