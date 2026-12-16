package com.hiveworkshop.rms.parsers.mdlx;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

/** 职责：用内存文本缓冲验证 MdlxModel 的 MDL 块装配、文本往返与失败原因。 */
public class MdlxModelMdlRoundTripTest {

	private ByteBuffer buffer(final String text) {
		return ByteBuffer.wrap(text.getBytes(StandardCharsets.US_ASCII));
	}

	@Test
	public void saveMdlEmitsFixedTextAndLoadsBack() {
		final MdlxModel model = new MdlxModel();
		model.setName("Footman");
		model.setBlendTime(150L);
		model.getExtent().setMin(new float[] { -1f, -2f, -3f });
		model.getExtent().setMax(new float[] { 4f, 5f, 6f });
		model.getExtent().setBoundsRadius(12.5f);

		final MdlxSequence sequence = new MdlxSequence();
		sequence.name = "Stand";
		sequence.interval[0] = 100L;
		sequence.interval[1] = 500L;
		sequence.flags = 1;
		sequence.moveSpeed = 270f;
		sequence.rarity = 0.25f;
		model.getSequences().add(sequence);
		model.getGlobalSequences().add(333L);

		final MdlxTexture texture = new MdlxTexture();
		texture.setPath("textures/a.blp");
		texture.setReplaceableId(1);
		texture.setWrapMode(MdlxTextureWrapMode.WRAP_BOTH);
		model.getTextures().add(texture);

		final ByteBuffer buffer = model.saveMdl();
		final String text = new String(buffer.array(), StandardCharsets.US_ASCII);
		assertEquals(text.length(), buffer.limit());
		assertTrue(text.contains("Version {\n\tFormatVersion 800,\n}\n"));
		assertTrue(text.contains("Model \"Footman\" {\n\tBlendTime 150,\n"));
		assertTrue(text.contains("MinimumExtent { -1.0, -2.0, -3.0 },"));
		assertTrue(text.contains("MaximumExtent { 4.0, 5.0, 6.0 },"));
		assertTrue(text.contains("BoundsRadius 12.5,"));
		assertTrue(text.contains("Sequences 1 {\n\tAnim \"Stand\" {"));
		assertTrue(text.contains("NonLooping,"));
		assertTrue(text.contains("MoveSpeed 270.0,"));
		assertTrue(text.contains("Rarity 0.25,"));
		assertTrue(text.contains("GlobalSequences 1 {\n\tDuration 333,\n}\n"));
		assertTrue(text.contains("Textures 1 {\n\tBitmap {"));
		assertTrue(text.contains("WrapWidth,"));
		assertTrue(text.contains("WrapHeight,"));

		final MdlxModel reloaded = new MdlxModel(buffer);
		assertEquals(800, reloaded.getVersion());
		assertEquals("Footman", reloaded.getName());
		assertEquals(150L, reloaded.getBlendTime());
		assertArrayEquals(new float[] { -1f, -2f, -3f }, reloaded.getExtent().getMin(), 0f);
		assertArrayEquals(new float[] { 4f, 5f, 6f }, reloaded.getExtent().getMax(), 0f);
		assertEquals(12.5f, reloaded.getExtent().getBoundsRadius(), 0f);
		assertEquals(1, reloaded.getSequences().size());
		assertEquals("Stand", reloaded.getSequences().get(0).getName());
		assertArrayEquals(new long[] { 100L, 500L }, reloaded.getSequences().get(0).getInterval());
		assertEquals(1, reloaded.getSequences().get(0).getFlags());
		assertEquals(270f, reloaded.getSequences().get(0).getMoveSpeed(), 0f);
		assertEquals(0.25f, reloaded.getSequences().get(0).getRarity(), 0f);
		assertEquals(1, reloaded.getGlobalSequences().size());
		assertEquals(333L, reloaded.getGlobalSequences().get(0).longValue());
		assertEquals(1, reloaded.getTextures().size());
		assertEquals("textures/a.blp", reloaded.getTextures().get(0).getPath());
		assertEquals(1, reloaded.getTextures().get(0).getReplaceableId());
		assertEquals(MdlxTextureWrapMode.WRAP_BOTH, reloaded.getTextures().get(0).getWrapMode());
	}

	@Test
	public void emptyMdlModelEmitsOnlyVersionAndModelBlocks() {
		final ByteBuffer buffer = new MdlxModel().saveMdl();
		assertEquals("Version {\n\tFormatVersion 800,\n}\nModel \"\" {\n\tBlendTime 0,\n}\n",
				new String(buffer.array(), StandardCharsets.US_ASCII));
		final MdlxModel reloaded = new MdlxModel(buffer);
		assertEquals(800, reloaded.getVersion());
		assertEquals("", reloaded.getName());
		assertTrue(reloaded.getSequences().isEmpty());
	}

	@Test
	public void versionAndModelBlocksRejectUnknownTokens() {
		final MdlxModel version = new MdlxModel();
		try {
			version.loadMdl(buffer("Version { Bogus 1 }"));
			fail("IllegalStateException expected");
		}
		catch (final IllegalStateException error) {
			assertEquals("Unknown token in Version: Bogus", error.getMessage());
		}

		final MdlxModel model = new MdlxModel();
		try {
			model.loadMdl(buffer("Model \"Footman\" { Bogus 1 }"));
			fail("IllegalStateException expected");
		}
		catch (final IllegalStateException error) {
			assertEquals("Unknown token in Model: Bogus", error.getMessage());
		}
	}
}
