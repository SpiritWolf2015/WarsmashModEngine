package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

/** 职责：用具名记录器验证单位与玩家状态通知器的全量分派、订阅与退订。 */
public class StateNotifierContractTest {

	@Test
	public void unitStateNotifierDispatchesEveryMethodToSubscribers() {
		final CUnitStateNotifier notifier = new CUnitStateNotifier();
		final RecordingCUnitStateListener listener = new RecordingCUnitStateListener();
		notifier.subscribe(listener);
		notifier.lifeChanged();
		notifier.manaChanged();
		notifier.ordersChanged();
		notifier.queueChanged();
		notifier.rallyPointChanged();
		notifier.waypointsChanged();
		notifier.heroStatsChanged();
		notifier.inventoryChanged();
		notifier.attacksChanged();
		notifier.abilitiesChanged();
		notifier.hideStateChanged();
		final List<String> calls = listener.getCalls();
		assertEquals(11, calls.size());
		assertEquals("lifeChanged", calls.get(0));
		assertEquals("manaChanged", calls.get(1));
		assertEquals("ordersChanged", calls.get(2));
		assertEquals("queueChanged", calls.get(3));
		assertEquals("rallyPointChanged", calls.get(4));
		assertEquals("waypointsChanged", calls.get(5));
		assertEquals("heroStatsChanged", calls.get(6));
		assertEquals("inventoryChanged", calls.get(7));
		assertEquals("attacksChanged", calls.get(8));
		assertEquals("abilitiesChanged", calls.get(9));
		assertEquals("hideStateChanged", calls.get(10));
		notifier.unsubscribe(listener);
		notifier.lifeChanged();
		notifier.hideStateChanged();
		assertEquals(11, calls.size());
	}

	@Test
	public void playerStateNotifierDispatchesEveryMethodToSubscribers() {
		final CPlayerStateNotifier notifier = new CPlayerStateNotifier();
		final RecordingCPlayerStateListener listener = new RecordingCPlayerStateListener();
		notifier.subscribe(listener);
		notifier.goldChanged();
		notifier.lumberChanged();
		notifier.foodChanged();
		notifier.upkeepChanged();
		notifier.heroDeath();
		notifier.heroTokensChanged();
		final List<String> calls = listener.getCalls();
		assertEquals(6, calls.size());
		assertEquals("goldChanged", calls.get(0));
		assertEquals("lumberChanged", calls.get(1));
		assertEquals("foodChanged", calls.get(2));
		assertEquals("upkeepChanged", calls.get(3));
		assertEquals("heroDeath", calls.get(4));
		assertEquals("heroTokensChanged", calls.get(5));
		notifier.unsubscribe(listener);
		notifier.goldChanged();
		assertEquals(6, calls.size());
	}
}
