package com.etheller.warsmash.parsers.fdf.datamodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证 FDF 帧定义的构造字段与集合初值。 */
public class FrameDefinitionTest {

	@Test
	public void constructorKeepsIdentityAndEmptyCollections() {
		final FrameDefinition frame = new FrameDefinition(FrameClass.Frame, "FRAME", "TestFrame");
		assertEquals(FrameClass.Frame, frame.getFrameClass());
		assertEquals("FRAME", frame.getFrameType());
		assertEquals("TestFrame", frame.getName());
		assertNotNull(frame.getInnerFrames());
		assertTrue(frame.getInnerFrames().isEmpty());
		assertNotNull(frame.getAnchors());
		assertNotNull(frame.getSetPoints());
	}
}
