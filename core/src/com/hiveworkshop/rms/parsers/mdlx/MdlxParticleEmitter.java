package com.hiveworkshop.rms.parsers.mdlx;

import java.util.Iterator;

import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenOutputStream;
import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlUtils;
import com.hiveworkshop.rms.util.BinaryReader;
import com.hiveworkshop.rms.util.BinaryWriter;

public class MdlxParticleEmitter extends MdlxGenericObject {
	public float emissionRate = 0;
	public float gravity = 0;
	public float longitude = 0;
	public float latitude = 0;
	public String path = "";
	public float lifeSpan = 0;
	public float speed = 0;

	public MdlxParticleEmitter() {
		super(0x1000);
	}

	@Override
	public void readMdx(final BinaryReader reader, final int version) {
		final int position = reader.position();
		final long size = reader.readUInt32();

		super.readMdx(reader, version);

		this.emissionRate = reader.readFloat32();
		this.gravity = reader.readFloat32();
		this.longitude = reader.readFloat32();
		this.latitude = reader.readFloat32();
		this.path = reader.read(260);
		this.lifeSpan = reader.readFloat32();
		this.speed = reader.readFloat32();

		readTimelines(reader, size - (reader.position() - position));
	}

	@Override
	public void writeMdx(final BinaryWriter writer, final int version) {
		writer.writeUInt32(getByteLength(version));

		super.writeMdx(writer, version);

		writer.writeFloat32(this.emissionRate);
		writer.writeFloat32(this.gravity);
		writer.writeFloat32(this.longitude);
		writer.writeFloat32(this.latitude);
		writer.writeWithNulls(this.path, 260);
		writer.writeFloat32(this.lifeSpan);
		writer.writeFloat32(this.speed);

		writeNonGenericAnimationChunks(writer);
	}

	@Override
	public void readMdl(final MdlTokenInputStream stream, final int version) {
		for (final String token : super.readMdlGeneric(stream)) {
						{
				final Object _sw185 = token;
				final boolean _swMatched185 = ((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185))) || ((MdlUtils.TOKEN_EMITTER_USES_TGA.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LONGITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_LONGITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LATITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_LATITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_VISIBILITY.equals(_sw185))) || ((MdlUtils.TOKEN_PARTICLE.equals(_sw185)));
				do {
					if (((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185)))) {

										this.flags |= 0x8000;
										break;

					}
					if (((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185))) || ((MdlUtils.TOKEN_EMITTER_USES_TGA.equals(_sw185)))) {

										this.flags |= 0x10000;
										break;

					}
					if (((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185))) || ((MdlUtils.TOKEN_EMITTER_USES_TGA.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_EMISSION_RATE.equals(_sw185)))) {

										this.emissionRate = stream.readFloat();
										break;

					}
					if (((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185))) || ((MdlUtils.TOKEN_EMITTER_USES_TGA.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_EMISSION_RATE.equals(_sw185)))) {

										readTimeline(stream, AnimationMap.KPEE);
										break;

					}
					if (((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185))) || ((MdlUtils.TOKEN_EMITTER_USES_TGA.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_GRAVITY.equals(_sw185)))) {

										this.gravity = stream.readFloat();
										break;

					}
					if (((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185))) || ((MdlUtils.TOKEN_EMITTER_USES_TGA.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_GRAVITY.equals(_sw185)))) {

										readTimeline(stream, AnimationMap.KPEG);
										break;

					}
					if (((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185))) || ((MdlUtils.TOKEN_EMITTER_USES_TGA.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LONGITUDE.equals(_sw185)))) {

										this.longitude = stream.readFloat();
										break;

					}
					if (((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185))) || ((MdlUtils.TOKEN_EMITTER_USES_TGA.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LONGITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_LONGITUDE.equals(_sw185)))) {

										readTimeline(stream, AnimationMap.KPLN);
										break;

					}
					if (((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185))) || ((MdlUtils.TOKEN_EMITTER_USES_TGA.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LONGITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_LONGITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LATITUDE.equals(_sw185)))) {

										this.latitude = stream.readFloat();
										break;

					}
					if (((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185))) || ((MdlUtils.TOKEN_EMITTER_USES_TGA.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LONGITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_LONGITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LATITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_LATITUDE.equals(_sw185)))) {

										readTimeline(stream, AnimationMap.KPLT);
										break;

					}
					if (((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185))) || ((MdlUtils.TOKEN_EMITTER_USES_TGA.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LONGITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_LONGITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LATITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_LATITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_VISIBILITY.equals(_sw185)))) {

										readTimeline(stream, AnimationMap.KPEV);
										break;

					}
					if (((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185))) || ((MdlUtils.TOKEN_EMITTER_USES_TGA.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LONGITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_LONGITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LATITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_LATITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_VISIBILITY.equals(_sw185))) || ((MdlUtils.TOKEN_PARTICLE.equals(_sw185)))) {
						 {
										final Iterator<String> iterator = readAnimatedBlock(stream);
										while (iterator.hasNext()) {
											final String subToken = iterator.next();
																{
												final Object _sw152 = subToken;
													if ((MdlUtils.TOKEN_STATIC_LIFE_SPAN.equals(_sw152))) {

																				this.lifeSpan = stream.readFloat();


													}
													else if ((MdlUtils.TOKEN_LIFE_SPAN.equals(_sw152))) {

																				readTimeline(stream, AnimationMap.KPEL);


													}
													else if ((MdlUtils.TOKEN_STATIC_INIT_VELOCITY.equals(_sw152))) {

																				this.speed = stream.readFloat();


													}
													else if ((MdlUtils.TOKEN_INIT_VELOCITY.equals(_sw152))) {

																				readTimeline(stream, AnimationMap.KPES);


													}
													else if ((MdlUtils.TOKEN_PATH.equals(_sw152))) {

																				this.path = stream.read();


													}
													else {

																				throw new RuntimeException(
																						"Unknown token in ParticleEmitter " + this.name + "'s Particle: " + subToken);

													}
											}
										}
									}
										break;

					}
					if (((MdlUtils.TOKEN_EMITTER_USES_MDL.equals(_sw185))) || ((MdlUtils.TOKEN_EMITTER_USES_TGA.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_EMISSION_RATE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_GRAVITY.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LONGITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_LONGITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_STATIC_LATITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_LATITUDE.equals(_sw185))) || ((MdlUtils.TOKEN_VISIBILITY.equals(_sw185))) || ((MdlUtils.TOKEN_PARTICLE.equals(_sw185))) || !_swMatched185) {

										throw new RuntimeException("Unknown token in ParticleEmitter " + this.name + ": " + token);

					}
				} while (false);
			throw new IllegalStateException("unreachable");
			}
		}
	}

	@Override
	public void writeMdl(final MdlTokenOutputStream stream, final int version) {
		stream.startObjectBlock(MdlUtils.TOKEN_PARTICLE_EMITTER, this.name);
		writeGenericHeader(stream);

		if ((this.flags & 0x8000) != 0) {
			stream.writeFlag(MdlUtils.TOKEN_EMITTER_USES_MDL);
		}

		if ((this.flags & 0x10000) != 0) {
			stream.writeFlag(MdlUtils.TOKEN_EMITTER_USES_TGA);
		}

		if (!writeTimeline(stream, AnimationMap.KPEE)) {
			stream.writeFloatAttrib(MdlUtils.TOKEN_STATIC_EMISSION_RATE, this.emissionRate);
		}

		if (!writeTimeline(stream, AnimationMap.KPEG)) {
			stream.writeFloatAttrib(MdlUtils.TOKEN_STATIC_GRAVITY, this.gravity);
		}

		if (!writeTimeline(stream, AnimationMap.KPLN)) {
			stream.writeFloatAttrib(MdlUtils.TOKEN_STATIC_LONGITUDE, this.longitude);
		}

		if (!writeTimeline(stream, AnimationMap.KPLT)) {
			stream.writeFloatAttrib(MdlUtils.TOKEN_STATIC_LATITUDE, this.latitude);
		}

		writeTimeline(stream, AnimationMap.KPEV);

		stream.startBlock(MdlUtils.TOKEN_PARTICLE);

		if (!writeTimeline(stream, AnimationMap.KPEL)) {
			stream.writeFloatAttrib(MdlUtils.TOKEN_STATIC_LIFE_SPAN, this.lifeSpan);
		}

		if (!writeTimeline(stream, AnimationMap.KPES)) {
			stream.writeFloatAttrib(MdlUtils.TOKEN_STATIC_INIT_VELOCITY, this.speed);
		}

		if (((this.flags & 0x8000) != 0) || ((this.flags & 0x10000) != 0)) {
			stream.writeAttrib(MdlUtils.TOKEN_PATH, this.path);
		}

		stream.endBlock();

		writeGenericTimelines(stream);

		stream.endBlock();
	}

	@Override
	public long getByteLength(final int version) {
		return 288 + super.getByteLength(version);
	}

	public float getEmissionRate() {
		return this.emissionRate;
	}

	public float getGravity() {
		return this.gravity;
	}

	public float getLongitude() {
		return this.longitude;
	}

	public float getLatitude() {
		return this.latitude;
	}

	public String getPath() {
		return this.path;
	}

	public float getLifeSpan() {
		return this.lifeSpan;
	}

	public float getSpeed() {
		return this.speed;
	}

	public void setEmissionRate(final float emissionRate) {
		this.emissionRate = emissionRate;
	}

	public void setGravity(final float gravity) {
		this.gravity = gravity;
	}

	public void setLongitude(final float longitude) {
		this.longitude = longitude;
	}

	public void setLatitude(final float latitude) {
		this.latitude = latitude;
	}

	public void setPath(final String path) {
		this.path = path;
	}

	public void setLifeSpan(final float lifeSpan) {
		this.lifeSpan = lifeSpan;
	}

	public void setSpeed(final float speed) {
		this.speed = speed;
	}
}
