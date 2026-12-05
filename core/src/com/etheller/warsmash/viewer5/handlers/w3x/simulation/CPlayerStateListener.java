package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.warsmash.util.SubscriberSetNotifier;

public interface CPlayerStateListener {
	void goldChanged();

	void lumberChanged();

	void foodChanged();

	void upkeepChanged();

	void heroDeath();

	void heroTokensChanged();


}
