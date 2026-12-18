package com.etheller.warsmash.viewer5.handlers.mdx;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：验证 MDX 动画轨道的强制插值类型与默认值静态表的固定映射。 */
public class SdStaticTablesContractTest {

	@Test
	public void forcedInterpolationTableKeepsDeclaredKeys() {
		assertEquals(0, Sd.forcedInterpMap.get(War3ID.fromString("KLAV")).intValue());
		assertEquals(0, Sd.forcedInterpMap.get(War3ID.fromString("KATV")).intValue());
		assertEquals(0, Sd.forcedInterpMap.get(War3ID.fromString("KPEV")).intValue());
		assertEquals(0, Sd.forcedInterpMap.get(War3ID.fromString("KP2V")).intValue());
		assertEquals(0, Sd.forcedInterpMap.get(War3ID.fromString("KRVS")).intValue());
		assertEquals(5, Sd.forcedInterpMap.size());
		assertFalse(Sd.forcedInterpMap.containsKey(War3ID.fromString("KMTF")));
		assertNull(Sd.forcedInterpMap.get(War3ID.fromString("KMTF")));
	}

	@Test
	public void defaultValueTableKeepsFixedFloatArrays() {
		assertArrayEquals(new float[] { 0 }, Sd.defVals.get(War3ID.fromString("KMTF")), 0.0001f);
		assertArrayEquals(new float[] { 1 }, Sd.defVals.get(War3ID.fromString("KMTA")), 0.0001f);
		assertArrayEquals(new float[] { 0, 0, 0 }, Sd.defVals.get(War3ID.fromString("KTTR")), 0.0001f);
		assertArrayEquals(new float[] { 0, 0, 0, 1 }, Sd.defVals.get(War3ID.fromString("KGRT")), 0.0001f);
		assertArrayEquals(new float[] { 1, 1, 1 }, Sd.defVals.get(War3ID.fromString("KGSC")), 0.0001f);
		assertArrayEquals(new float[] { 0 }, Sd.defVals.get(War3ID.fromString("KCRL")), 0.0001f);
		assertNull(Sd.defVals.get(War3ID.fromString("ZZZZ")));
		assertTrue(Sd.defVals.size() >= 40);
		assertTrue(Sd.defVals.containsKey(War3ID.fromString("KGTR")));
	}
}
