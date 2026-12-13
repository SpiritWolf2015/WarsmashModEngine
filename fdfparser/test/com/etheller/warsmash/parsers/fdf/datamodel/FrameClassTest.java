package com.etheller.warsmash.parsers.fdf.datamodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/** 职责：验证 FDF 帧类枚举的稳定性。 */
public class FrameClassTest {

	@Test
	public void enumKeepsFourValues() {
		assertEquals(4, FrameClass.values().length);
		assertEquals(FrameClass.Frame, FrameClass.valueOf("Frame"));
		assertEquals(FrameClass.String, FrameClass.valueOf("String"));
		assertNotNull(FrameClass.valueOf("Texture"));
		assertNotNull(FrameClass.valueOf("Layer"));
	}
}
