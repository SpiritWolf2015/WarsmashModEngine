package com.hiveworkshop.rms.parsers.mdlx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.util.War3ID;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxFloatArrayTimeline;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxFloatTimeline;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxUInt32Timeline;

import org.junit.jupiter.api.Test;

/** 职责：验证块描述符与时间线描述符的分派结果、默认值与可重复创建契约。 */
public class MdlxBlockDescriptorContractTest {

	@Test
	public void blockDescriptorsCreateExpectedTypes() {
		final MdlxBlockDescriptor<?>[] descriptors = {
			MdlxBlockDescriptor.ATTACHMENT, MdlxBlockDescriptor.BONE, MdlxBlockDescriptor.CAMERA,
			MdlxBlockDescriptor.COLLISION_SHAPE, MdlxBlockDescriptor.EVENT_OBJECT, MdlxBlockDescriptor.GEOSET,
			MdlxBlockDescriptor.GEOSET_ANIMATION, MdlxBlockDescriptor.HELPER, MdlxBlockDescriptor.LIGHT,
			MdlxBlockDescriptor.LAYER, MdlxBlockDescriptor.MATERIAL, MdlxBlockDescriptor.PARTICLE_EMITTER,
			MdlxBlockDescriptor.PARTICLE_EMITTER2, MdlxBlockDescriptor.PARTICLE_EMITTER_POPCORN,
			MdlxBlockDescriptor.RIBBON_EMITTER, MdlxBlockDescriptor.SEQUENCE, MdlxBlockDescriptor.TEXTURE,
			MdlxBlockDescriptor.TEXTURE_ANIMATION, MdlxBlockDescriptor.FACE_EFFECT
		};
		final String expected = "MdlxAttachment MdlxBone MdlxCamera MdlxCollisionShape MdlxEventObject "
				+ "MdlxGeoset MdlxGeosetAnimation MdlxHelper MdlxLight MdlxLayer MdlxMaterial "
				+ "MdlxParticleEmitter MdlxParticleEmitter2 MdlxParticleEmitterPopcorn MdlxRibbonEmitter "
				+ "MdlxSequence MdlxTexture MdlxTextureAnimation MdlxFaceEffect";
		final String[] names = expected.split(" ");
		assertEquals(names.length, descriptors.length);
		for (int i = 0; i < descriptors.length; i++) {
			final Object created = descriptors[i].create();
			assertNotNull(created);
			assertEquals(names[i], created.getClass().getSimpleName());
			assertNotSame(created, descriptors[i].create());
		}
	}

	@Test
	public void descriptorsCreateBlocksWithDocumentedDefaults() {
		final MdlxTexture texture = MdlxBlockDescriptor.TEXTURE.create();
		assertEquals(0, texture.getReplaceableId());
		assertEquals("", texture.getPath());
		assertEquals(MdlxTextureWrapMode.REPEAT_BOTH, texture.getWrapMode());

		final MdlxBone bone = MdlxBlockDescriptor.BONE.create();
		assertEquals("", bone.getName());
		assertEquals(-1, bone.getObjectId());
		assertEquals(-1, bone.getParentId());
		assertEquals(0x100, bone.getFlags());
		assertEquals(-1, bone.getGeosetId());
		assertEquals(-1, bone.getGeosetAnimationId());

		final MdlxSequence sequence = MdlxBlockDescriptor.SEQUENCE.create();
		assertEquals("", sequence.getName());
		assertEquals(0L, sequence.getSyncPoint());
		assertEquals(0, sequence.getFlags());

		final MdlxLayer layer = MdlxBlockDescriptor.LAYER.create();
		assertEquals(-1, layer.getTextureId());
		assertEquals(1f, layer.getAlpha(), 0f);
		assertEquals(MdlxLayerFilterMode2.NONE, layer.getFilterMode());
	}

	@Test
	public void animationMapDispatchesTimelineImplementations() {
		assertEquals("KGTR", AnimationMap.KGTR.getWar3id().asStringValue());
		assertEquals("Translation", AnimationMap.KGTR.getMdlToken());
		assertSame(AnimationMap.KGTR, AnimationMap.ID_TO_TAG.get(War3ID.fromString("KGTR")));
		assertEquals(AnimationMap.values().length, AnimationMap.ID_TO_TAG.size());

		final MdlxFloatArrayTimeline vector3 = (MdlxFloatArrayTimeline) AnimationMap.KGTR
				.getImplementation().createTimeline();
		assertEquals(3, vector3.getArraySize());
		final MdlxFloatArrayTimeline vector4 = (MdlxFloatArrayTimeline) AnimationMap.KGRT
				.getImplementation().createTimeline();
		assertEquals(4, vector4.getArraySize());
		assertTrue(AnimationMap.KMTA.getImplementation().createTimeline() instanceof MdlxFloatTimeline);
		assertTrue(AnimationMap.KMTF.getImplementation().createTimeline() instanceof MdlxUInt32Timeline);
	}

	@Test
	public void timelineDescriptorsCreateExpectedTypes() {
		assertEquals("MdlxUInt32Timeline", MdlxTimelineDescriptor.UINT32_TIMELINE
				.createTimeline().getClass().getSimpleName());
		assertEquals("MdlxFloatTimeline", MdlxTimelineDescriptor.FLOAT_TIMELINE
				.createTimeline().getClass().getSimpleName());
		assertEquals(3, ((MdlxFloatArrayTimeline) MdlxTimelineDescriptor.VECTOR3_TIMELINE
				.createTimeline()).getArraySize());
		assertEquals(4, ((MdlxFloatArrayTimeline) MdlxTimelineDescriptor.VECTOR4_TIMELINE
				.createTimeline()).getArraySize());
		assertNotSame(MdlxTimelineDescriptor.FLOAT_TIMELINE.createTimeline(),
				MdlxTimelineDescriptor.FLOAT_TIMELINE.createTimeline());
	}

	@Test
	public void interpolationAndWrapModesConvertIds() {
		assertEquals(InterpolationType.DONT_INTERP, InterpolationType.getType(0));
		assertEquals(InterpolationType.LINEAR, InterpolationType.getType(1));
		assertEquals(InterpolationType.HERMITE, InterpolationType.getType(2));
		assertEquals(InterpolationType.BEZIER, InterpolationType.getType(3));
		assertTrue(InterpolationType.BEZIER.tangential());
		assertTrue(!InterpolationType.LINEAR.tangential());
		assertEquals("Hermite", InterpolationType.HERMITE.toString());

		assertEquals(MdlxTextureWrapMode.REPEAT_BOTH, MdlxTextureWrapMode.fromId(0));
		assertEquals(MdlxTextureWrapMode.WRAP_WIDTH, MdlxTextureWrapMode.fromId(1));
		assertEquals(MdlxTextureWrapMode.WRAP_HEIGHT, MdlxTextureWrapMode.fromId(2));
		assertEquals(MdlxTextureWrapMode.WRAP_BOTH, MdlxTextureWrapMode.fromId(3));
		assertTrue(MdlxTextureWrapMode.WRAP_BOTH.isWrapWidth());
		assertTrue(MdlxTextureWrapMode.WRAP_BOTH.isWrapHeight());
		assertTrue(!MdlxTextureWrapMode.WRAP_WIDTH.isWrapHeight());
	}
}
