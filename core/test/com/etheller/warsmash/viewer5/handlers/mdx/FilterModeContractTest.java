package com.etheller.warsmash.viewer5.handlers.mdx;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.badlogic.gdx.graphics.GL20;
import com.hiveworkshop.rms.parsers.mdlx.MdlxLayerFilterMode2;
import com.hiveworkshop.rms.parsers.mdlx.MdlxParticleEmitter2FilterMode2;

import org.junit.jupiter.api.Test;

/** 职责：验证 MDX 层与粒子发射器过滤模式到 OpenGL 混合常量的全分派及枚举工具。 */
public class FilterModeContractTest {

	private static final int[] BLEND = { GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA };
	private static final int[] ADDITIVE_ALPHA = { GL20.GL_SRC_ALPHA, GL20.GL_ONE };
	private static final int[] MODULATE = { GL20.GL_ZERO, GL20.GL_SRC_COLOR };
	private static final int[] MODULATE_2X = { GL20.GL_DST_COLOR, GL20.GL_SRC_COLOR };
	private static final int[] ERROR_DEFAULT = { 0, 0 };

	@Test
	public void layerFilterModeDispatchesEveryDeclaredValue() {
		assertArrayEquals(ERROR_DEFAULT, FilterMode.layerFilterMode(MdlxLayerFilterMode2.NONE));
		assertArrayEquals(ERROR_DEFAULT, FilterMode.layerFilterMode(MdlxLayerFilterMode2.TRANSPARENT));
		assertArrayEquals(BLEND, FilterMode.layerFilterMode(MdlxLayerFilterMode2.BLEND));
		assertArrayEquals(ADDITIVE_ALPHA, FilterMode.layerFilterMode(MdlxLayerFilterMode2.ADDITIVE));
		assertArrayEquals(ADDITIVE_ALPHA, FilterMode.layerFilterMode(MdlxLayerFilterMode2.ADDALPHA));
		assertArrayEquals(MODULATE, FilterMode.layerFilterMode(MdlxLayerFilterMode2.MODULATE));
		assertArrayEquals(MODULATE_2X, FilterMode.layerFilterMode(MdlxLayerFilterMode2.MODULATE2X));
	}

	@Test
	public void emitterFilterModeDispatchesEveryDeclaredValue() {
		assertArrayEquals(BLEND, FilterMode.emitterFilterMode(MdlxParticleEmitter2FilterMode2.BLEND));
		assertArrayEquals(ADDITIVE_ALPHA, FilterMode.emitterFilterMode(MdlxParticleEmitter2FilterMode2.ADDITIVE));
		assertArrayEquals(MODULATE, FilterMode.emitterFilterMode(MdlxParticleEmitter2FilterMode2.MODULATE));
		assertArrayEquals(MODULATE_2X, FilterMode.emitterFilterMode(MdlxParticleEmitter2FilterMode2.MODULATE2X));
		assertArrayEquals(BLEND, FilterMode.emitterFilterMode(MdlxParticleEmitter2FilterMode2.ALPHAKEY));
	}

	@Test
	public void layerEnumConvertersKeepDeclaredTokens() {
		assertSame(MdlxLayerFilterMode2.BLEND, MdlxLayerFilterMode2.fromId(2));
		assertEquals(2, MdlxLayerFilterMode2.nameToId("Blend"));
		assertEquals(-1, MdlxLayerFilterMode2.nameToId("Unknown"));
		assertSame(MdlxLayerFilterMode2.MODULATE2X, MdlxLayerFilterMode2.nameToFilter("Modulate2x"));
		assertNull(MdlxLayerFilterMode2.nameToFilter("Unknown"));
		assertEquals("AddAlpha", MdlxLayerFilterMode2.ADDALPHA.toString());
		assertEquals(7, MdlxLayerFilterMode2.values().length);
	}

	@Test
	public void emitterEnumConvertersKeepDeclaredTokens() {
		assertSame(MdlxParticleEmitter2FilterMode2.ALPHAKEY, MdlxParticleEmitter2FilterMode2.fromId(4));
		assertEquals(3, MdlxParticleEmitter2FilterMode2.nameToId("Modulate2x"));
		assertEquals(-1, MdlxParticleEmitter2FilterMode2.nameToId("Unknown"));
		assertEquals("AlphaKey", MdlxParticleEmitter2FilterMode2.ALPHAKEY.toString());
		assertEquals(5, MdlxParticleEmitter2FilterMode2.values().length);
	}
}
