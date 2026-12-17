package com.hiveworkshop.rms.parsers.mdlx;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

import org.junit.jupiter.api.Test;

/** 职责：用内存字节数组验证 MDLX 各块 800/900/1000 版本的字段往返、长度与版本特有分支。 */
public class MdlxVersionedBinaryRoundTripTest {

	private static void roundTrip(final MdlxChunk source, final MdlxBlock target, final int version) {
		final long length = source.getByteLength(version);
		final BinaryWriter writer = new BinaryWriter((int) length);
		((MdlxBlock) source).writeMdx(writer, version);
		assertEquals(length, writer.position());
		target.readMdx(new BinaryReader(writer.buffer), version);
	}

	private static MdlxGeoset geoset() {
		final MdlxGeoset geoset = new MdlxGeoset();
		geoset.vertices = new float[] { 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f, 0f };
		geoset.normals = new float[] { 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f };
		geoset.uvSets = new float[][] { new float[] { 0f, 0f, 1f, 0f, 0f, 1f } };
		geoset.vertexGroups = new short[] { 0, 0, 0 };
		geoset.faces = new int[] { 0, 1, 2 };
		geoset.faceTypeGroups = new long[] { 4L };
		geoset.faceGroups = new long[] { 3L };
		geoset.matrixGroups = new long[] { 3L };
		geoset.matrixIndices = new long[] { 0L, 0L, 0L };
		geoset.materialId = 2L;
		geoset.selectionGroup = 1L;
		return geoset;
	}

	@Test
	public void layerVersionFieldsRoundTripAt800And1000() {
		final MdlxLayer source = MdlxBlockDescriptor.LAYER.create();
		source.setFilterMode(MdlxLayerFilterMode2.ADDITIVE);
		source.setTextureId(4);
		source.setTextureAnimationId(3);
		source.coordId = 5L;
		source.setAlpha(0.25f);
		source.emissiveGain = 2.5f;
		source.fresnelColor = new float[] { 0.1f, 0.2f, 0.3f };
		source.fresnelOpacity = 0.4f;
		source.fresnelTeamColor = 0.6f;
		assertEquals(28L, source.getByteLength(800));
		assertEquals(32L, source.getByteLength(900));
		assertEquals(52L, source.getByteLength(1000));

		final MdlxLayer version800 = MdlxBlockDescriptor.LAYER.create();
		roundTrip(source, version800, 800);
		assertEquals(4, version800.getTextureId());
		assertEquals(0.25f, version800.getAlpha(), 0f);
		assertEquals(MdlxLayerFilterMode2.ADDITIVE, version800.getFilterMode());
		assertEquals(1f, version800.emissiveGain, 0f);

		final MdlxLayer version1000 = MdlxBlockDescriptor.LAYER.create();
		roundTrip(source, version1000, 1000);
		assertEquals(2.5f, version1000.emissiveGain, 0f);
		assertArrayEquals(new float[] { 0.1f, 0.2f, 0.3f }, version1000.fresnelColor, 0f);
		assertEquals(0.4f, version1000.fresnelOpacity, 0f);
		assertEquals(0.6f, version1000.fresnelTeamColor, 0f);
	}

	@Test
	public void materialShaderOnlyExistsAboveVersion800() {
		final MdlxMaterial source = MdlxBlockDescriptor.MATERIAL.create();
		source.priorityPlane = 3;
		source.flags |= 0x1;
		source.shader = "ShaderA";
		assertEquals(20L, source.getByteLength(800));
		assertEquals(100L, source.getByteLength(1000));
		final MdlxMaterial version800 = MdlxBlockDescriptor.MATERIAL.create();
		roundTrip(source, version800, 800);
		assertEquals(3, version800.priorityPlane);
		assertEquals("", version800.shader);
		final MdlxMaterial version1000 = MdlxBlockDescriptor.MATERIAL.create();
		roundTrip(source, version1000, 1000);
		assertEquals("ShaderA", version1000.shader);
	}

	@Test
	public void geosetVersionFieldsTangentsAndSkinRoundTrip() {
		final MdlxGeoset source = geoset();
		source.lod = 2;
		source.lodName = "LodB";
		source.tangents = new float[] { 1f, 0f, 0f, 1f };
		source.skin = new short[] { 1, 2, 3, 4, 5, 6, 7, 8 };
		assertEquals(source.getByteLength(800) + 84L + 24L + 16L, source.getByteLength(1000));

		final MdlxGeoset version800 = new MdlxGeoset();
		roundTrip(source, version800, 800);
		assertEquals(0, version800.lod);
		assertNull(version800.tangents);
		assertNull(version800.skin);
		assertArrayEquals(new float[] { 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f, 0f }, version800.vertices, 0f);

		final MdlxGeoset version1000 = new MdlxGeoset();
		roundTrip(source, version1000, 1000);
		assertEquals(2, version1000.lod);
		assertEquals("LodB", version1000.lodName);
		assertArrayEquals(new float[] { 1f, 0f, 0f, 1f }, version1000.tangents, 0f);
		assertArrayEquals(new short[] { 1, 2, 3, 4, 5, 6, 7, 8 }, version1000.skin);
		assertEquals(1, version1000.uvSets.length);
	}

	@Test
	public void particleEmitter2RoundTripsAllBinaryFields() {
		final MdlxParticleEmitter2 source = MdlxBlockDescriptor.PARTICLE_EMITTER2.create();
		source.setName("Emitter2A");
		source.setObjectId(7);
		source.setParentId(-1);
		source.speed = 12.5f;
		source.variation = 2f;
		source.latitude = 0.25f;
		source.gravity = 3.5f;
		source.lifeSpan = 4f;
		source.emissionRate = 90f;
		source.length = 5f;
		source.width = 6f;
		source.filterMode = MdlxParticleEmitter2FilterMode2.ADDITIVE;
		source.rows = 2L;
		source.columns = 3L;
		source.headOrTail = MdlxParticleEmitter2HeadOrTail.TAIL;
		source.tailLength = 7f;
		source.timeMiddle = 0.5f;
		source.segmentColors[0] = new float[] { 1f, 0f, 0f };
		source.segmentAlphas = new short[] { 10, 20, 30 };
		source.segmentScaling = new float[] { 1f, 2f, 3f };
		source.headIntervals[0] = new long[] { 1L, 2L, 3L };
		source.tailIntervals[1] = new long[] { 4L, 5L, 6L };
		source.textureId = 1;
		source.squirt = 1L;
		source.priorityPlane = 2;
		source.replaceableId = 3L;
		final long length = source.getByteLength(800);
		assertEquals(271L, length);

		final MdlxParticleEmitter2 target = MdlxBlockDescriptor.PARTICLE_EMITTER2.create();
		roundTrip(source, target, 800);
		assertEquals("Emitter2A", target.getName());
		assertEquals(12.5f, target.speed, 0f);
		assertEquals(2f, target.variation, 0f);
		assertEquals(0.25f, target.latitude, 0f);
		assertEquals(MdlxParticleEmitter2FilterMode2.ADDITIVE, target.filterMode);
		assertEquals(MdlxParticleEmitter2HeadOrTail.TAIL, target.headOrTail);
		assertArrayEquals(new short[] { 10, 20, 30 }, target.segmentAlphas);
		assertArrayEquals(new long[] { 1L, 2L, 3L }, target.headIntervals[0]);
		assertArrayEquals(new long[] { 4L, 5L, 6L }, target.tailIntervals[1]);
		assertEquals(1, target.textureId);
		assertEquals(3L, target.replaceableId);
	}

	@Test
	public void ribbonAndEmitterVersionPayloadsRoundTrip() {
		final MdlxRibbonEmitter ribbon = MdlxBlockDescriptor.RIBBON_EMITTER.create();
		ribbon.setName("RibbonA");
		ribbon.heightAbove = 2f;
		ribbon.heightBelow = 3f;
		ribbon.alpha = 0.5f;
		ribbon.color = new float[] { 1f, 0.5f, 0.25f };
		ribbon.lifeSpan = 4f;
		ribbon.textureSlot = 1L;
		ribbon.emissionRate = 30L;
		ribbon.rows = 2L;
		ribbon.columns = 3L;
		ribbon.materialId = 5;
		ribbon.gravity = 9.5f;
		final MdlxRibbonEmitter ribbonTarget = MdlxBlockDescriptor.RIBBON_EMITTER.create();
		roundTrip(ribbon, ribbonTarget, 800);
		assertEquals("RibbonA", ribbonTarget.getName());
		assertEquals(2f, ribbonTarget.heightAbove, 0f);
		assertArrayEquals(new float[] { 1f, 0.5f, 0.25f }, ribbonTarget.color, 0f);
		assertEquals(9.5f, ribbonTarget.gravity, 0f);

		final MdlxParticleEmitter emitter = MdlxBlockDescriptor.PARTICLE_EMITTER.create();
		emitter.setName("EmitterA");
		emitter.emissionRate = 12.5f;
		emitter.gravity = 2f;
		emitter.path = "particles/fire.blp";
		final MdlxParticleEmitter emitterTarget = MdlxBlockDescriptor.PARTICLE_EMITTER.create();
		roundTrip(emitter, emitterTarget, 800);
		assertEquals("EmitterA", emitterTarget.getName());
		assertEquals(12.5f, emitterTarget.emissionRate, 0f);
		assertEquals("particles/fire.blp", emitterTarget.path);
	}
}
