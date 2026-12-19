package com.hiveworkshop.rms.parsers.mdlx;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** 职责：验证粒子发射器块的可变字段默认值与 setter/getter 往返。 */
public class MdlxParticleEmitterValuesContractTest {

	@Test
	public void declaredFieldsKeepDefaultsAndRoundTrip() {
		final MdlxParticleEmitter emitter = new MdlxParticleEmitter();
		assertEquals(0f, emitter.getEmissionRate(), 0.0001f);
		assertEquals(0f, emitter.getGravity(), 0.0001f);
		assertEquals(0f, emitter.getLongitude(), 0.0001f);
		assertEquals(0f, emitter.getLatitude(), 0.0001f);
		assertEquals("", emitter.getPath());
		assertEquals(0f, emitter.getLifeSpan(), 0.0001f);
		assertEquals(0f, emitter.getSpeed(), 0.0001f);
		emitter.setEmissionRate(1.5f);
		emitter.setGravity(2.5f);
		emitter.setLongitude(3.5f);
		emitter.setLatitude(4.5f);
		emitter.setPath("textures\\particle.blp");
		emitter.setLifeSpan(5.5f);
		emitter.setSpeed(6.5f);
		assertEquals(1.5f, emitter.getEmissionRate(), 0.0001f);
		assertEquals(2.5f, emitter.getGravity(), 0.0001f);
		assertEquals(3.5f, emitter.getLongitude(), 0.0001f);
		assertEquals(4.5f, emitter.getLatitude(), 0.0001f);
		assertEquals("textures\\particle.blp", emitter.getPath());
		assertEquals(5.5f, emitter.getLifeSpan(), 0.0001f);
		assertEquals(6.5f, emitter.getSpeed(), 0.0001f);
	}
}
