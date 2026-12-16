package com.hiveworkshop.rms.parsers.mdlx;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.BufferUnderflowException;

import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

import org.junit.jupiter.api.Test;

/** 职责：用内存字节数组验证各模型块的 readMdx/writeMdx 字段往返、默认值与边界等价类。 */
public class MdlxBlockBinaryRoundTripTest {

	private BinaryWriter writeBlock(final MdlxBlock block, final int version, final int capacity) {
		final BinaryWriter writer = new BinaryWriter(capacity);
		block.writeMdx(writer, version);
		return writer;
	}

	private void readBlock(final MdlxBlock block, final BinaryWriter writer, final int version) {
		block.readMdx(new BinaryReader(writer.buffer), version);
	}

	@Test
	public void textureRoundTripsWithFixedSize() {
		final MdlxTexture source = new MdlxTexture();
		source.setReplaceableId(2);
		source.setPath("textures/footman.blp");
		source.setWrapMode(MdlxTextureWrapMode.WRAP_BOTH);
		final BinaryWriter writer = writeBlock(source, 800, 268);
		assertEquals(268, writer.position());

		final MdlxTexture target = new MdlxTexture();
		readBlock(target, writer, 800);
		assertEquals(2, target.getReplaceableId());
		assertEquals("textures/footman.blp", target.getPath());
		assertEquals(MdlxTextureWrapMode.WRAP_BOTH, target.getWrapMode());
	}

	@Test
	public void boneRoundTripsGenericHeaderAndIds() {
		final MdlxBone source = new MdlxBone();
		source.setName("BoneA");
		source.setObjectId(7);
		source.setParentId(3);
		source.setGeosetId(4);
		source.setGeosetAnimationId(9);
		final int length = (int) source.getByteLength(800);
		assertEquals(104, length);
		final BinaryWriter writer = writeBlock(source, 800, length);
		assertEquals(length, writer.position());

		final MdlxBone target = new MdlxBone();
		readBlock(target, writer, 800);
		assertEquals("BoneA", target.getName());
		assertEquals(7, target.getObjectId());
		assertEquals(3, target.getParentId());
		assertEquals(4, target.getGeosetId());
		assertEquals(9, target.getGeosetAnimationId());
		assertEquals(0x100, target.getFlags());
	}

	@Test
	public void helperAndAttachmentRoundTrip() {
		final MdlxHelper helper = new MdlxHelper();
		helper.setName("Origin");
		helper.setObjectId(0);
		final int helperLength = (int) helper.getByteLength(800);
		assertEquals(96, helperLength);
		final BinaryWriter helperWriter = writeBlock(helper, 800, helperLength);
		assertEquals(helperLength, helperWriter.position());
		final MdlxHelper helperTarget = new MdlxHelper();
		readBlock(helperTarget, helperWriter, 800);
		assertEquals("Origin", helperTarget.getName());
		assertEquals(0, helperTarget.getObjectId());

		final MdlxAttachment attachment = MdlxBlockDescriptor.ATTACHMENT.create();
		attachment.setName("Hand");
		attachment.setAttachmentId(5);
		attachment.setPath("units/footman.mdx");
		final int length = (int) attachment.getByteLength(800);
		final BinaryWriter writer = writeBlock(attachment, 800, length);
		assertEquals(length, writer.position());
		final MdlxAttachment target = MdlxBlockDescriptor.ATTACHMENT.create();
		readBlock(target, writer, 800);
		assertEquals("Hand", target.getName());
		assertEquals(5, target.getAttachmentId());
		assertEquals("units/footman.mdx", target.getPath());
		assertEquals(0x800, target.getFlags());
	}

	@Test
	public void eventObjectRoundTripsKeyFrames() {
		final MdlxEventObject source = new MdlxEventObject();
		source.setName("EventA");
		source.setGlobalSequenceId(2);
		source.setKeyFrames(new long[] { 100L, 500L, 900L });
		final int length = (int) source.getByteLength(800);
		final BinaryWriter writer = writeBlock(source, 800, length);
		assertEquals(length, writer.position());

		final MdlxEventObject target = new MdlxEventObject();
		readBlock(target, writer, 800);
		assertEquals("EventA", target.getName());
		assertEquals(2, target.getGlobalSequenceId());
		assertArrayEquals(new long[] { 100L, 500L, 900L }, target.getKeyFrames());
	}

	@Test
	public void cameraRoundTripsStaticFields() {
		final MdlxCamera source = MdlxBlockDescriptor.CAMERA.create();
		source.setName("CameraA");
		source.setPosition(new float[] { 1f, 2f, 3f });
		source.setFieldOfView(0.75f);
		source.setFarClippingPlane(1000f);
		source.setNearClippingPlane(10f);
		source.setTargetPosition(new float[] { 4f, 5f, 6f });
		final int length = (int) source.getByteLength(800);
		assertEquals(120, length);
		final BinaryWriter writer = writeBlock(source, 800, length);
		assertEquals(length, writer.position());

		final MdlxCamera target = MdlxBlockDescriptor.CAMERA.create();
		readBlock(target, writer, 800);
		assertEquals("CameraA", target.getName());
		assertArrayEquals(new float[] { 1f, 2f, 3f }, target.getPosition(), 0f);
		assertEquals(0.75f, target.getFieldOfView(), 0f);
		assertEquals(1000f, target.getFarClippingPlane(), 0f);
		assertEquals(10f, target.getNearClippingPlane(), 0f);
		assertArrayEquals(new float[] { 4f, 5f, 6f }, target.getTargetPosition(), 0f);
	}

	@Test
	public void animatedBlocksRoundTripDefaults() {
		final MdlxGeosetAnimation geosetAnimation = new MdlxGeosetAnimation();
		geosetAnimation.alpha = 0.5f;
		geosetAnimation.geosetId = 2;
		final int geosetLength = (int) geosetAnimation.getByteLength(800);
		assertEquals(28, geosetLength);
		final BinaryWriter geosetWriter = writeBlock(geosetAnimation, 800, geosetLength);
		assertEquals(geosetLength, geosetWriter.position());
		final MdlxGeosetAnimation geosetTarget = new MdlxGeosetAnimation();
		readBlock(geosetTarget, geosetWriter, 800);
		assertEquals(0.5f, geosetTarget.getAlpha(), 0f);
		assertEquals(2, geosetTarget.getGeosetId());
		assertArrayEquals(new float[] { 1f, 1f, 1f }, geosetTarget.getColor(), 0f);

		final MdlxTextureAnimation textureAnimation = new MdlxTextureAnimation();
		final int textureLength = (int) textureAnimation.getByteLength(800);
		assertEquals(4, textureLength);
		final BinaryWriter textureWriter = writeBlock(textureAnimation, 800, textureLength);
		assertEquals(textureLength, textureWriter.position());
		final MdlxTextureAnimation textureTarget = new MdlxTextureAnimation();
		readBlock(textureTarget, textureWriter, 800);
		assertEquals(4L, textureTarget.getByteLength(800));
	}

	@Test
	public void lightRoundTripsPayloadFields() {
		final MdlxLight source = MdlxBlockDescriptor.LIGHT.create();
		source.setName("LightA");
		source.setType(MdlxLightType2.DIRECTIONAL);
		source.setAttenuation(new float[] { 10f, 200f });
		source.setColor(new float[] { 1f, 0.5f, 0.25f });
		source.setIntensity(2.5f);
		source.setAmbientColor(new float[] { 0.1f, 0.2f, 0.3f });
		source.setAmbientIntensity(0.75f);
		final int length = (int) source.getByteLength(800);
		final BinaryWriter writer = writeBlock(source, 800, length);
		assertEquals(length, writer.position());

		final MdlxLight target = MdlxBlockDescriptor.LIGHT.create();
		readBlock(target, writer, 800);
		assertEquals("LightA", target.getName());
		assertEquals(MdlxLightType2.DIRECTIONAL, target.getType());
		assertArrayEquals(new float[] { 10f, 200f }, target.getAttenuation(), 0f);
		assertArrayEquals(new float[] { 1f, 0.5f, 0.25f }, target.getColor(), 0f);
		assertEquals(2.5f, target.getIntensity(), 0f);
		assertArrayEquals(new float[] { 0.1f, 0.2f, 0.3f }, target.getAmbientColor(), 0f);
		assertEquals(0.75f, target.getAmbientIntensity(), 0f);
	}

	@Test
	public void collisionShapeRoundTripsSphereAndBox() {
		final MdlxCollisionShape sphere = MdlxBlockDescriptor.COLLISION_SHAPE.create();
		sphere.setName("SphereA");
		sphere.vertices[0] = new float[] { 1f, 2f, 3f };
		sphere.setBoundsRadius(4f);
		final int sphereLength = (int) sphere.getByteLength(800);
		final BinaryWriter sphereWriter = writeBlock(sphere, 800, sphereLength);
		assertEquals(sphereLength, sphereWriter.position());
		final MdlxCollisionShape sphereTarget = MdlxBlockDescriptor.COLLISION_SHAPE.create();
		readBlock(sphereTarget, sphereWriter, 800);
		assertEquals("SphereA", sphereTarget.getName());
		assertEquals(MdlxCollisionShapeType2.SPHERE, sphereTarget.getType());
		assertArrayEquals(new float[] { 1f, 2f, 3f }, sphereTarget.getVertices()[0], 0f);
		assertEquals(4f, sphereTarget.getBoundsRadius(), 0f);

		final MdlxCollisionShape box = MdlxBlockDescriptor.COLLISION_SHAPE.create();
		box.setType(MdlxCollisionShapeType2.BOX);
		box.vertices[0] = new float[] { -1f, -2f, -3f };
		box.vertices[1] = new float[] { 1f, 2f, 3f };
		final int boxLength = (int) box.getByteLength(800);
		final BinaryWriter boxWriter = writeBlock(box, 800, boxLength);
		assertEquals(boxLength, boxWriter.position());
		final MdlxCollisionShape boxTarget = MdlxBlockDescriptor.COLLISION_SHAPE.create();
		readBlock(boxTarget, boxWriter, 800);
		assertEquals(MdlxCollisionShapeType2.BOX, boxTarget.getType());
		assertArrayEquals(new float[] { -1f, -2f, -3f }, boxTarget.getVertices()[0], 0f);
		assertArrayEquals(new float[] { 1f, 2f, 3f }, boxTarget.getVertices()[1], 0f);
		assertEquals(0f, boxTarget.getBoundsRadius(), 0f);
	}

	@Test
	public void faceEffectAndLayerRoundTrip() {
		final MdlxFaceEffect face = new MdlxFaceEffect();
		face.type = "FaceFX";
		face.path = "face.fx";
		final BinaryWriter faceWriter = writeBlock(face, 800, 340);
		assertEquals(340, faceWriter.position());
		final MdlxFaceEffect faceTarget = new MdlxFaceEffect();
		readBlock(faceTarget, faceWriter, 800);
		assertEquals("FaceFX", faceTarget.type);
		assertEquals("face.fx", faceTarget.path);

		final MdlxLayer layer = MdlxBlockDescriptor.LAYER.create();
		layer.setTextureId(4);
		layer.setAlpha(0.25f);
		layer.setFilterMode(MdlxLayerFilterMode2.ADDITIVE);
		final int length = (int) layer.getByteLength(800);
		final BinaryWriter writer = writeBlock(layer, 800, length);
		assertEquals(length, writer.position());
		final MdlxLayer target = MdlxBlockDescriptor.LAYER.create();
		readBlock(target, writer, 800);
		assertEquals(4, target.getTextureId());
		assertEquals(0.25f, target.getAlpha(), 0f);
		assertEquals(MdlxLayerFilterMode2.ADDITIVE, target.getFilterMode());
	}

	@Test
	public void materialAndEmitterRoundTrip() {
		final MdlxMaterial material = MdlxBlockDescriptor.MATERIAL.create();
		material.priorityPlane = 3;
		material.layers.add(new MdlxLayer());
		final int materialLength = (int) material.getByteLength(800);
		final BinaryWriter materialWriter = writeBlock(material, 800, materialLength);
		assertEquals(materialLength, materialWriter.position());
		final MdlxMaterial materialTarget = MdlxBlockDescriptor.MATERIAL.create();
		readBlock(materialTarget, materialWriter, 800);
		assertEquals(3, materialTarget.priorityPlane);
		assertEquals(1, materialTarget.layers.size());

		final MdlxParticleEmitter emitter = MdlxBlockDescriptor.PARTICLE_EMITTER.create();
		emitter.setName("EmitterA");
		emitter.emissionRate = 12.5f;
		emitter.gravity = 2f;
		emitter.path = "particles/fire.blp";
		final int emitterLength = (int) emitter.getByteLength(800);
		final BinaryWriter emitterWriter = writeBlock(emitter, 800, emitterLength);
		assertEquals(emitterLength, emitterWriter.position());
		final MdlxParticleEmitter emitterTarget = MdlxBlockDescriptor.PARTICLE_EMITTER.create();
		readBlock(emitterTarget, emitterWriter, 800);
		assertEquals("EmitterA", emitterTarget.getName());
		assertEquals(12.5f, emitterTarget.emissionRate, 0f);
		assertEquals(2f, emitterTarget.gravity, 0f);
		assertEquals("particles/fire.blp", emitterTarget.path);
	}

	@Test
	public void truncatedBufferAndInvalidIdsFailWithReason() {
		final BinaryWriter truncated = new BinaryWriter(4);
		truncated.writeInt32(7);
		try {
			final MdlxTexture texture = new MdlxTexture();
			readBlock(texture, truncated, 800);
			fail("BufferUnderflowException expected");
		}
		catch (final BufferUnderflowException error) {
			assertEquals(BufferUnderflowException.class, error.getClass());
		}

		try {
			MdlxTextureWrapMode.fromId(4);
			fail("ArrayIndexOutOfBoundsException expected");
		}
		catch (final ArrayIndexOutOfBoundsException error) {
			assertEquals(ArrayIndexOutOfBoundsException.class, error.getClass());
		}
	}
}
