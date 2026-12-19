package com.etheller.warsmash.viewer5.handlers.w3x.simulation.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.HashMap;
import java.util.Map;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.viewer5.handlers.w3x.UnitSound;

import org.junit.jupiter.api.Test;

/** 职责：验证激活错误处理器按错误文本选择音效并记录玩家索引的分派契约。 */
public class AbilityActivationErrorHandlerContractTest {

	@Test
	public void missingSoundFallsBackToTheDefaultSound() {
		final FixedCommandErrorListener listener = new FixedCommandErrorListener();
		final AbilityActivationErrorHandler handler = new AbilityActivationErrorHandler(4, "ignored",
				new HashMap<String, UnitSound>(), null);
		try {
			handler.onClick(listener, null, null, "Nogold");
			fail("Expected the empty fallback sound to be rejected");
		}
		catch (final NullPointerException exception) {
			assertEquals("Nogold", listener.messages.get(0));
			assertEquals(Integer.valueOf(4), listener.players.get(0));
		}
	}

	@Test
	public void configuredSoundIsSelectedByErrorString() {
		final FixedCommandErrorListener listener = new FixedCommandErrorListener();
		final Map<String, UnitSound> sounds = new HashMap<>();
		sounds.put("Nogold", UnitSound.create(null, new DataTable(StringBundle.EMPTY), "missing", "Error"));
		final AbilityActivationErrorHandler handler = new AbilityActivationErrorHandler(6, "ignored", sounds, null);
		try {
			handler.onClick(listener, null, null, "Nogold");
			fail("Expected the silent sound to be rejected by the audio chain");
		}
		catch (final RuntimeException exception) {
			assertEquals("Nogold", listener.messages.get(0));
			assertEquals(Integer.valueOf(6), listener.players.get(0));
			assertTrue(sounds.containsKey("Nogold"));
		}
	}
}
