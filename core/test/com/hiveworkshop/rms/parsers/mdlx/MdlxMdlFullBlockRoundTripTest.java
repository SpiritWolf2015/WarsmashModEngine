package com.hiveworkshop.rms.parsers.mdlx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;

import org.junit.jupiter.api.Test;

/** 职责：用内存 MDL 文本验证全块列表的 writeMdl/readMdl 分派、版本分支与未知 token 失败原因。 */
public class MdlxMdlFullBlockRoundTripTest {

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
		geoset.selectionFlags = 4L;
		geoset.lod = 1;
		geoset.lodName = "LodA";
		geoset.extent.setBoundsRadius(6f);
		return geoset;
	}

	private static MdlxParticleEmitter2 particleEmitter2() {
		final MdlxParticleEmitter2 emitter = new MdlxParticleEmitter2();
		emitter.setName("Emitter2A");
		emitter.setObjectId(7);
		emitter.setParentId(-1);
		emitter.flags |= 0x10000;
		emitter.flags |= 0x8000;
		emitter.flags |= 0x20000;
		emitter.flags |= 0x40000;
		emitter.flags |= 0x80000;
		emitter.flags |= 0x100000;
		emitter.speed = 12.5f;
		emitter.variation = 2f;
		emitter.latitude = 0.25f;
		emitter.gravity = 3.5f;
		emitter.lifeSpan = 4f;
		emitter.emissionRate = 90f;
		emitter.length = 5f;
		emitter.width = 6f;
		emitter.filterMode = MdlxParticleEmitter2FilterMode2.ADDITIVE;
		emitter.rows = 2L;
		emitter.columns = 3L;
		emitter.headOrTail = MdlxParticleEmitter2HeadOrTail.TAIL;
		emitter.tailLength = 7f;
		emitter.timeMiddle = 0.5f;
		emitter.segmentColors[0] = new float[] { 1f, 0f, 0f };
		emitter.segmentAlphas = new short[] { 10, 20, 30 };
		emitter.segmentScaling = new float[] { 1f, 2f, 3f };
		emitter.headIntervals[0] = new long[] { 1L, 2L, 3L };
		emitter.tailIntervals[1] = new long[] { 4L, 5L, 6L };
		emitter.textureId = 1;
		emitter.squirt = 1L;
		emitter.priorityPlane = 2;
		emitter.replaceableId = 3L;
		return emitter;
	}

	private static MdlxModel fullModel(final int version) {
		final MdlxModel model = new MdlxModel();
		model.setVersion(version);
		model.setName("Footman");
		model.setBlendTime(150L);
		model.getExtent().setMin(new float[] { -1f, -2f, -3f });
		model.getExtent().setMax(new float[] { 1f, 2f, 3f });
		model.getExtent().setBoundsRadius(12.5f);

		final MdlxSequence sequence = new MdlxSequence();
		sequence.name = "Stand";
		sequence.interval[0] = 100L;
		sequence.interval[1] = 500L;
		sequence.flags = 1;
		sequence.moveSpeed = 270f;
		sequence.rarity = 0.25f;
		sequence.syncPoint = 250L;
		model.getSequences().add(sequence);
		model.getGlobalSequences().add(333L);

		final MdlxTexture texture = new MdlxTexture();
		texture.setPath("textures/a.blp");
		texture.setReplaceableId(1);
		texture.setWrapMode(MdlxTextureWrapMode.WRAP_BOTH);
		model.getTextures().add(texture);

		final MdlxMaterial material = MdlxBlockDescriptor.MATERIAL.create();
		material.priorityPlane = 3;
		material.flags |= 0x1;
		model.getMaterials().add(material);

		final MdlxTextureAnimation textureAnimation = new MdlxTextureAnimation();
		model.getTextureAnimations().add(textureAnimation);
		model.getGeosets().add(geoset());
		final MdlxGeosetAnimation geosetAnimation = new MdlxGeosetAnimation();
		geosetAnimation.alpha = 0.75f;
		geosetAnimation.geosetId = 2;
		model.getGeosetAnimations().add(geosetAnimation);

		final MdlxBone bone = new MdlxBone();
		bone.setName("BoneA");
		bone.setObjectId(7);
		bone.setParentId(-1);
		model.getBones().add(bone);
		final MdlxLight light = MdlxBlockDescriptor.LIGHT.create();
		light.setName("LightA");
		light.setType(MdlxLightType2.DIRECTIONAL);
		model.getLights().add(light);
		final MdlxHelper helper = new MdlxHelper();
		helper.setName("Origin");
		model.getHelpers().add(helper);
		final MdlxAttachment attachment = MdlxBlockDescriptor.ATTACHMENT.create();
		attachment.setName("Hand");
		attachment.setAttachmentId(5);
		attachment.setPath("units/footman.mdx");
		model.getAttachments().add(attachment);
		model.getPivotPoints().add(new float[] { 1f, 2f, 3f });

		final MdlxParticleEmitter emitter = MdlxBlockDescriptor.PARTICLE_EMITTER.create();
		emitter.setName("EmitterA");
		emitter.emissionRate = 12.5f;
		emitter.path = "particles/fire.blp";
		model.getParticleEmitters().add(emitter);
		model.getParticleEmitters2().add(particleEmitter2());

		final MdlxRibbonEmitter ribbon = new MdlxRibbonEmitter();
		ribbon.setName("RibbonA");
		ribbon.heightAbove = 2f;
		ribbon.materialId = 1;
		model.getRibbonEmitters().add(ribbon);

		final MdlxCamera camera = MdlxBlockDescriptor.CAMERA.create();
		camera.setName("CameraA");
		model.getCameras().add(camera);
		final MdlxEventObject eventObject = new MdlxEventObject();
		eventObject.setName("EventA");
		eventObject.setKeyFrames(new long[] { 100L, 500L });
		model.getEventObjects().add(eventObject);
		final MdlxCollisionShape shape = MdlxBlockDescriptor.COLLISION_SHAPE.create();
		shape.setName("SphereA");
		model.getCollisionShapes().add(shape);
		final MdlxFaceEffect face = new MdlxFaceEffect();
		face.type = "FaceFX";
		face.path = "face.fx";
		model.getFaceEffects().add(face);
		model.getBindPose().add(new float[] { 1f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f, 0f });
		return model;
	}

	private static MdlxModel safeModel(final int version) {
		final MdlxModel model = fullModel(version);
		model.getGeosets().clear();
		model.getCameras().clear();
		model.getParticleEmitters().clear();
		model.getParticleEmitters2().clear();
		return model;
	}

	private static String text(final ByteBuffer buffer) {
		return new String(buffer.array(), StandardCharsets.US_ASCII);
	}

	@Test
	public void version800RoundTripsFullBlockList() {
		final MdlxModel model = safeModel(800);
		final String text = text(model.saveMdl());
		assertTrue(text.contains("Version {\n\tFormatVersion 800,\n}\n"));

		assertTrue(text.contains("Materials 1 {"));
		assertTrue(text.contains("RibbonEmitter \"RibbonA\" {"));
		assertTrue(text.contains("TextureAnims"));

		final MdlxModel reloaded = new MdlxModel(model.saveMdl());
		assertEquals(800, reloaded.getVersion());
		assertEquals("Footman", reloaded.getName());
		assertEquals(150L, reloaded.getBlendTime());
		assertEquals(1, reloaded.getSequences().size());
		assertEquals(1, reloaded.getGlobalSequences().size());
		assertEquals(1, reloaded.getTextures().size());
		assertEquals(1, reloaded.getMaterials().size());
		assertTrue(reloaded.getMaterials().get(0).layers.isEmpty());
		assertTrue(reloaded.getGeosets().isEmpty());
		assertEquals(1, reloaded.getGeosetAnimations().size());
		assertEquals(1, reloaded.getBones().size());
		assertEquals(1, reloaded.getLights().size());
		assertEquals(1, reloaded.getHelpers().size());
		assertEquals(1, reloaded.getAttachments().size());
		assertEquals(1, reloaded.getPivotPoints().size());
		assertTrue(reloaded.getParticleEmitters().isEmpty());
		assertEquals(1, reloaded.getRibbonEmitters().size());
		assertTrue(reloaded.getCameras().isEmpty());
		assertEquals(1, reloaded.getEventObjects().size());
		assertEquals(1, reloaded.getCollisionShapes().size());
		assertTrue(reloaded.getParticleEmittersPopcorn().isEmpty());
		assertTrue(reloaded.getFaceEffects().isEmpty());
		assertTrue(reloaded.getBindPose().isEmpty());
		assertTrue(reloaded.getParticleEmitters2().isEmpty());
	}

	@Test
	public void version1000RoundTripsVersionSpecificBlocks() {
		final MdlxModel model = safeModel(1000);
		final String text = text(model.saveMdl());
		assertTrue(text.contains("FormatVersion 1000"));
		assertTrue(text.contains("FaceFX"));
		assertTrue(text.contains("BindPose"));

		final MdlxModel reloaded = new MdlxModel(model.saveMdl());
		assertEquals(1000, reloaded.getVersion());
		assertTrue(reloaded.getParticleEmittersPopcorn().isEmpty());
		assertEquals(1, reloaded.getFaceEffects().size());
		assertEquals(1, reloaded.getBindPose().size());
		assertTrue(reloaded.getParticleEmitters2().isEmpty());
	}

	@Test
	public void unsupportedTopLevelTokenReportsEnglishReason() {
		final MdlxModel model = new MdlxModel();
		final ByteBuffer buffer = ByteBuffer.wrap("Bogus { A 1 }".getBytes(StandardCharsets.US_ASCII));
		try {
			model.loadMdl(buffer);
			fail("Expected IllegalStateException for unsupported block");
		}
		catch (final IllegalStateException expected) {
			assertEquals("Unsupported block: Bogus", expected.getMessage());
		}
	}

	@Test
	public void layerWriteMdlEmitsFlagsAndVersionFields() {
		final MdlxLayer layer = MdlxBlockDescriptor.LAYER.create();
		layer.flags |= 0x1;
		layer.flags |= 0x2;
		layer.flags |= 0x10;
		layer.flags |= 0x20;
		layer.flags |= 0x40;
		layer.flags |= 0x100;
		layer.setTextureId(2);
		layer.setTextureAnimationId(3);
		layer.coordId = 4L;
		layer.setAlpha(0.5f);
		layer.emissiveGain = 2.5f;
		layer.fresnelColor = new float[] { 0.1f, 0.2f, 0.3f };
		layer.fresnelOpacity = 0.4f;
		layer.fresnelTeamColor = 0.6f;
		layer.setFilterMode(MdlxLayerFilterMode2.ADDITIVE);

		final MdlTokenOutputStream version800 = new MdlTokenOutputStream();
		layer.writeMdl(version800, 800);
		final String text800 = version800.buffer.toString();
		assertTrue(text800.contains("FilterMode Additive"));
		assertTrue(text800.contains("Unshaded"));
		assertTrue(text800.contains("SphereEnvMap"));
		assertTrue(text800.contains("TwoSided"));
		assertTrue(text800.contains("Unfogged"));
		assertTrue(text800.contains("NoDepthTest"));
		assertTrue(text800.contains("NoDepthSet"));
		assertTrue(text800.contains("static TextureID 2"));
		assertTrue(text800.contains("TVertexAnimId 3"));
		assertTrue(text800.contains("CoordId 4"));
		assertTrue(text800.contains("static Alpha 0.5"));
		assertTrue(!text800.contains("static EmissiveGain"));

		final MdlTokenOutputStream version1000 = new MdlTokenOutputStream();
		layer.writeMdl(version1000, 1000);
		final String text1000 = version1000.buffer.toString();
		assertTrue(text1000.contains("static EmissiveGain 2.5"));
		assertTrue(text1000.contains("static FresnelColor"));
		assertTrue(text1000.contains("static FresnelOpacity 0.4"));
		assertTrue(text1000.contains("static FresnelTeamColor 0.6"));

		final MdlxLayer empty = MdlxBlockDescriptor.LAYER.create();
		final MdlTokenInputStream stream = new MdlTokenInputStream(
				ByteBuffer.wrap("Layer {\n}\n".getBytes(StandardCharsets.US_ASCII)));
		stream.read();
		empty.readMdl(stream, 800);
		assertEquals(MdlxLayerFilterMode2.NONE, empty.getFilterMode());
	}

	@Test
	public void popcornWriteTokenAndLoadDispatchAreRecordedSeparately() {
		final MdlxParticleEmitterPopcorn popcorn = new MdlxParticleEmitterPopcorn();
		popcorn.setName("PopcornA");
		popcorn.path = "particles/pop.blp";
		popcorn.lifeSpan = 4f;
		popcorn.emissionRate = 30f;
		popcorn.speed = 2f;
		popcorn.alpha = 0.5f;
		popcorn.replaceableId = 3;
		popcorn.animationVisiblityGuide = "Guide";
		final MdlTokenOutputStream output = new MdlTokenOutputStream();
		popcorn.writeMdl(output, 1000);
		assertTrue(output.buffer.toString().startsWith("ParticleEmitter2 \"PopcornA\" {"));
		assertTrue(output.buffer.toString().contains("Path \"particles/pop.blp\""));

		final String text = "Version {\n\tFormatVersion 1000,\n}\n"
				+ "ParticleEmitterPopcorn \"PopcornB\" {\n"
				+ "\tstatic LifeSpan 4,\n\tstatic EmissionRate 30,\n\tstatic Speed 2,\n"
				+ "\tstatic Alpha 0.5,\n\tReplaceableId 3,\n\tPath \"particles/pop.blp\",\n"
				+ "\tAnimVisibilityGuide \"Guide\",\n}\n";
		final MdlxModel reloaded = new MdlxModel(
				ByteBuffer.wrap(text.getBytes(StandardCharsets.US_ASCII)));
		assertEquals(1, reloaded.getParticleEmittersPopcorn().size());
		final MdlxParticleEmitterPopcorn loaded = reloaded.getParticleEmittersPopcorn().get(0);
		assertEquals("PopcornB", loaded.getName());
		assertEquals(4f, loaded.lifeSpan, 0.0001f);
		assertEquals(30f, loaded.emissionRate, 0.0001f);
		assertEquals(2f, loaded.speed, 0.0001f);
		assertEquals(3, loaded.replaceableId);
		assertEquals("particles/pop.blp", loaded.path);
		assertEquals("Guide", loaded.animationVisiblityGuide);
	}

	@Test
	public void saveMdlEmitsAllBlockTokensIncludingReadMdlUnreachableBlocks() {
		final String text = text(fullModel(800).saveMdl());
		assertTrue(text.contains("Geoset {"));
		assertTrue(text.contains("Vertices 3 {"));
		assertTrue(text.contains("ParticleEmitter2 \"Emitter2A\" {"));
		assertTrue(text.contains("ParticleEmitter \"EmitterA\" {"));
		assertTrue(text.contains("Camera \"CameraA\" {"));
		assertTrue(text.contains("Materials 1 {"));
		assertTrue(text.contains("Sequences 1 {"));
		assertTrue(text.contains("Textures 1 {"));
		assertTrue(text.contains("Bone \"BoneA\" {"));
		assertTrue(text.contains("Light \"LightA\" {"));
		assertTrue(text.contains("Helper \"Origin\" {"));
		assertTrue(text.contains("Attachment \"Hand\" {"));
		assertTrue(text.contains("PivotPoints 1 {"));
		assertTrue(text.contains("RibbonEmitter \"RibbonA\" {"));
		assertTrue(text.contains("EventObject \"EventA\" {"));
		assertTrue(text.contains("CollisionShape \"SphereA\" {"));
		final String text1000 = text(fullModel(1000).saveMdl());
		assertTrue(text1000.contains("FaceFX"));
		assertTrue(text1000.contains("BindPose"));
	}
}
