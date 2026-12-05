package com.hiveworkshop.rms.parsers.mdlx;

import com.hiveworkshop.rms.util.Descriptor;

public interface MdlxBlockDescriptor<E> extends Descriptor<E> {

	MdlxBlockDescriptor<MdlxAttachment> ATTACHMENT = new MdlxAttachmentDescriptor();

	MdlxBlockDescriptor<MdlxBone> BONE = new MdlxBoneDescriptor();

	MdlxBlockDescriptor<MdlxCamera> CAMERA = new MdlxCameraDescriptor();

	MdlxBlockDescriptor<MdlxCollisionShape> COLLISION_SHAPE = new MdlxCollisionShapeDescriptor();

	MdlxBlockDescriptor<MdlxEventObject> EVENT_OBJECT = new MdlxEventObjectDescriptor();

	MdlxBlockDescriptor<MdlxGeoset> GEOSET = new MdlxGeosetDescriptor();

	MdlxBlockDescriptor<MdlxGeosetAnimation> GEOSET_ANIMATION = new MdlxGeosetAnimationDescriptor();

	MdlxBlockDescriptor<MdlxHelper> HELPER = new MdlxHelperDescriptor();

	MdlxBlockDescriptor<MdlxLight> LIGHT = new MdlxLightDescriptor();

	MdlxBlockDescriptor<MdlxLayer> LAYER = new MdlxLayerDescriptor();

	MdlxBlockDescriptor<MdlxMaterial> MATERIAL = new MdlxMaterialDescriptor();

	MdlxBlockDescriptor<MdlxParticleEmitter> PARTICLE_EMITTER = new MdlxParticleEmitterDescriptor();

	MdlxBlockDescriptor<MdlxParticleEmitter2> PARTICLE_EMITTER2 = new MdlxParticleEmitter2Descriptor();

	MdlxBlockDescriptor<MdlxParticleEmitterPopcorn> PARTICLE_EMITTER_POPCORN = new MdlxParticleEmitterPopcornDescriptor();

	MdlxBlockDescriptor<MdlxRibbonEmitter> RIBBON_EMITTER = new MdlxRibbonEmitterDescriptor();

	MdlxBlockDescriptor<MdlxSequence> SEQUENCE = new MdlxSequenceDescriptor();

	MdlxBlockDescriptor<MdlxTexture> TEXTURE = new MdlxTextureDescriptor();

	MdlxBlockDescriptor<MdlxTextureAnimation> TEXTURE_ANIMATION = new MdlxTextureAnimationDescriptor();

	MdlxBlockDescriptor<MdlxFaceEffect> FACE_EFFECT = new MdlxFaceEffectDescriptor();
}
