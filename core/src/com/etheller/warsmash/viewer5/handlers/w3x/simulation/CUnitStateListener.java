package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import com.etheller.warsmash.util.SubscriberSetNotifier;

public interface CUnitStateListener {
	void lifeChanged(); // hp (current) changes

	void manaChanged();

	void ordersChanged();

	void queueChanged();

	void rallyPointChanged();

	void waypointsChanged();

	void heroStatsChanged();

	void inventoryChanged();

	void attacksChanged();

	void abilitiesChanged();

    void hideStateChanged();


}
