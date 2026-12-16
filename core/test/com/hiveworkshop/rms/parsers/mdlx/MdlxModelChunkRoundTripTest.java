package com.hiveworkshop.rms.parsers.mdlx;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import com.etheller.warsmash.util.War3ID;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

import org.junit.jupiter.api.Test;

/** 职责：用内存字节数组验证 MdlxModel 的 chunk 装配、字段往返与非法输入等价类。 */
public class MdlxModelChunkRoundTripTest {

	@Test
	public void emptyModelWritesFixedHeaderAndReloads() {
		final MdlxModel model = new MdlxModel();
		assertEquals(396, model.getByteLength());
		assertEquals(800, model.getVersion());
		assertEquals("", model.getName());
		assertEquals("", model.getAnimationFile());
		assertEquals(0L, model.getBlendTime());
		assertEquals(0f, model.getExtent().getBoundsRadius(), 0f);

		final ByteBuffer buffer = model.saveMdx();
		assertEquals(396, buffer.limit());
		final BinaryReader reader = new BinaryReader(buffer);
		assertEquals("MDLX", new War3ID(reader.readTag()).asStringValue());
		assertEquals("VERS", new War3ID(reader.readTag()).asStringValue());
		assertEquals(4L, reader.readUInt32());
		assertEquals(800L, reader.readUInt32());
		assertEquals("MODL", new War3ID(reader.readTag()).asStringValue());
		assertEquals(372L, reader.readUInt32());
		assertEquals(24, reader.position());

		final MdlxModel reloaded = new MdlxModel(buffer);
		assertEquals(396, reloaded.getByteLength());
		assertEquals(800, reloaded.getVersion());
		assertEquals("", reloaded.getName());
		assertEquals("", reloaded.getAnimationFile());
		assertEquals(0L, reloaded.getBlendTime());
		assertEquals(0f, reloaded.getExtent().getBoundsRadius(), 0f);
		assertTrue(reloaded.getSequences().isEmpty());
		assertTrue(reloaded.getGlobalSequences().isEmpty());
		assertTrue(reloaded.getTextures().isEmpty());
		assertTrue(reloaded.getBones().isEmpty());
		assertTrue(reloaded.getUnknownChunks().isEmpty());
	}

	@Test
	public void populatedChunksRoundTripFields() {
		final MdlxModel model = new MdlxModel();
		model.setName("Footman");
		model.setAnimationFile("anim.mdls");
		model.setBlendTime(150L);
		model.getExtent().setBoundsRadius(12.5f);
		model.getExtent().setMin(new float[] { -1f, -2f, -3f });
		model.getExtent().setMax(new float[] { 4f, 5f, 6f });

		final MdlxSequence sequence = new MdlxSequence();
		sequence.name = "Stand";
		sequence.interval[0] = 100L;
		sequence.interval[1] = 500L;
		sequence.moveSpeed = 270f;
		model.getSequences().add(sequence);
		model.getGlobalSequences().add(333L);
		model.getGlobalSequences().add(1000L);

		final MdlxTexture texture = new MdlxTexture();
		texture.setPath("textures/footman.blp");
		texture.setReplaceableId(1);
		texture.setWrapMode(MdlxTextureWrapMode.WRAP_BOTH);
		model.getTextures().add(texture);
		model.getPivotPoints().add(new float[] { 1f, 2f, 3f });

		final MdlxBone bone = new MdlxBone();
		bone.setName("BoneA");
		bone.setObjectId(7);
		bone.setParentId(-1);
		bone.setGeosetId(3);
		model.getBones().add(bone);

		final BinaryWriter junk = new BinaryWriter(3);
		junk.writeUInt8((short) 1);
		junk.writeUInt8((short) 2);
		junk.writeUInt8((short) 3);
		model.getUnknownChunks().add(new MdlxUnknownChunk(new BinaryReader(junk.buffer), 3,
				War3ID.fromString("JUNK")));

		final int expectedLength = model.getByteLength();
		final ByteBuffer buffer = model.saveMdx();
		assertEquals(expectedLength, buffer.limit());

		final MdlxModel reloaded = new MdlxModel(buffer);
		assertEquals(expectedLength, reloaded.getByteLength());
		assertEquals("Footman", reloaded.getName());
		assertEquals("anim.mdls", reloaded.getAnimationFile());
		assertEquals(150L, reloaded.getBlendTime());
		assertEquals(12.5f, reloaded.getExtent().getBoundsRadius(), 0f);
		assertArrayEquals(new float[] { -1f, -2f, -3f }, reloaded.getExtent().getMin(), 0f);
		assertArrayEquals(new float[] { 4f, 5f, 6f }, reloaded.getExtent().getMax(), 0f);
		assertEquals(1, reloaded.getSequences().size());
		assertEquals("Stand", reloaded.getSequences().get(0).getName());
		assertEquals(500L, reloaded.getSequences().get(0).getInterval()[1]);
		assertEquals(270f, reloaded.getSequences().get(0).getMoveSpeed(), 0f);
		assertEquals(2, reloaded.getGlobalSequences().size());
		assertEquals(333L, reloaded.getGlobalSequences().get(0).longValue());
		assertEquals(1000L, reloaded.getGlobalSequences().get(1).longValue());
		assertEquals(1, reloaded.getTextures().size());
		assertEquals("textures/footman.blp", reloaded.getTextures().get(0).getPath());
		assertEquals(1, reloaded.getTextures().get(0).getReplaceableId());
		assertEquals(MdlxTextureWrapMode.WRAP_BOTH, reloaded.getTextures().get(0).getWrapMode());
		assertEquals(1, reloaded.getPivotPoints().size());
		assertArrayEquals(new float[] { 1f, 2f, 3f }, reloaded.getPivotPoints().get(0), 0f);
		assertEquals(1, reloaded.getBones().size());
		assertEquals("BoneA", reloaded.getBones().get(0).getName());
		assertEquals(7, reloaded.getBones().get(0).getObjectId());
		assertEquals(3, reloaded.getBones().get(0).getGeosetId());
		assertEquals(1, reloaded.getUnknownChunks().size());
		assertEquals("JUNK", reloaded.getUnknownChunks().get(0).tag.asStringValue());
		assertArrayEquals(new short[] { 1, 2, 3 }, reloaded.getUnknownChunks().get(0).chunk);
		assertEquals(11L, reloaded.getUnknownChunks().get(0).getByteLength(800));
	}

	@Test
	public void version900WritesExtendedChunks() {
		final MdlxModel model = new MdlxModel();
		model.setVersion(900);
		final MdlxFaceEffect face = new MdlxFaceEffect();
		face.type = "FaceFX";
		face.path = "face.fx";
		model.getFaceEffects().add(face);
		final float[] matrix = new float[12];
		for (int i = 0; i < matrix.length; i++) {
			matrix[i] = i + 0.5f;
		}
		model.getBindPose().add(matrix);

		assertEquals(804, model.getByteLength());
		final ByteBuffer buffer = model.saveMdx();
		assertEquals(804, buffer.limit());

		final MdlxModel reloaded = new MdlxModel(buffer);
		assertEquals(900, reloaded.getVersion());
		assertEquals(1, reloaded.getFaceEffects().size());
		assertEquals("FaceFX", reloaded.getFaceEffects().get(0).type);
		assertEquals("face.fx", reloaded.getFaceEffects().get(0).path);
		assertEquals(1, reloaded.getBindPose().size());
		assertArrayEquals(matrix, reloaded.getBindPose().get(0), 0f);
	}

	@Test
	public void wrongMagicNumberThrowsWithReason() {
		final BinaryWriter writer = new BinaryWriter(8);
		writer.writeTag(War3ID.fromString("NOPE").getValue());
		writer.writeUInt32(0L);
		final MdlxModel model = new MdlxModel();
		try {
			model.loadMdx(writer.buffer);
			fail("WrongMagicNumber expected");
		}
		catch (final IllegalStateException error) {
			assertEquals("WrongMagicNumber", error.getMessage());
		}
	}

	@Test
	public void emptyTextBufferRejectsAndUnsupportedBlockThrows() {
		// load 先读取开头四个字节判定格式，空缓冲不满足这一最低长度契约
		try {
			new MdlxModel(ByteBuffer.wrap("".getBytes(StandardCharsets.US_ASCII)));
			fail("IndexOutOfBoundsException expected");
		}
		catch (final IndexOutOfBoundsException error) {
			assertEquals(IndexOutOfBoundsException.class, error.getClass());
		}

		final MdlxModel model = new MdlxModel();
		try {
			model.load(ByteBuffer.wrap("Nonsense 1 {\n}\n".getBytes(StandardCharsets.US_ASCII)));
			fail("Unsupported block expected");
		}
		catch (final IllegalStateException error) {
			assertEquals("Unsupported block: Nonsense", error.getMessage());
		}
	}
}
