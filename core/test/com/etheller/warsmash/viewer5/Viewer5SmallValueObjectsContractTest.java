package com.etheller.warsmash.viewer5;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** 职责：验证 viewer5 基础层的路径、纹理映射、网格单元、渲染批次与音频小值对象公开契约。 */
public class Viewer5SmallValueObjectsContractTest {

	@Test
	public void solvedPathKeepsFieldsAndGetters() {
		final SolvedPath path = new SolvedPath("Textures\\foot.blp", "blp", true);
		assertEquals("Textures\\foot.blp", path.getFinalSrc());
		assertEquals("blp", path.getExtension());
		assertTrue(path.isFetch());
		assertEquals("Textures\\foot.blp", path.finalSrc);
		assertEquals("blp", path.extension);
		assertTrue(path.fetch);
	}

	@Test
	public void textureMapperCopiesProvidedMapAndLooksUpKeys() {
		final Map<Object, Texture> textures = new HashMap<>();
		textures.put("key", null);
		final TextureMapper mapper = new TextureMapper(null, textures);
		assertNull(mapper.model);
		assertNull(mapper.get("key"));
		assertNull(mapper.get("missing"));
		textures.put("other", null);
		assertFalse(mapper.textures.containsKey("other"));
		assertTrue(new TextureMapper(null).textures.isEmpty());
	}

	@Test
	public void gridCellKeepsBoundsAndInstanceList() {
		final GridCell cell = new GridCell(1f, 2f, 3f, 4f);
		assertEquals(1f, cell.left, 0.0001f);
		assertEquals(2f, cell.right, 0.0001f);
		assertEquals(3f, cell.bottom, 0.0001f);
		assertEquals(4f, cell.top, 0.0001f);
		assertEquals(-1, cell.plane);
		assertFalse(cell.visible);
		cell.add(null);
		cell.remove(null);
		cell.clear();
		assertEquals(-1, cell.plane);
	}

	@Test
	public void renderBatchAddsReplacesAndRejectsInvalidCount() {
		final FixedRenderBatch batch = new FixedRenderBatch();
		assertNull(batch.scene);
		assertNull(batch.model);
		assertNull(batch.textureMapper);
		assertEquals(0, batch.count);
		batch.add(null);
		assertEquals(1, batch.count);
		assertEquals(1, batch.instances.size());
		batch.clear();
		assertEquals(0, batch.count);
		assertEquals(1, batch.instances.size());
		batch.add(null);
		assertEquals(1, batch.count);
		assertEquals(1, batch.instances.size());
		batch.count = 5;
		try {
			batch.add(null);
			fail("count greater than size must be rejected");
		}
		catch (final IllegalStateException e) {
			assertEquals("count > size", e.getMessage());
		}
	}

	@Test
	public void audioPannerUsesListenerPositionAndDistanceSquares() {
		final Listener listener = Listener.DO_NOTHING;
		listener.setPosition(0f, 0f, 0f);
		final AudioPanner panner = new AudioContextAudioPanner2(new AudioContext(listener, null), listener);
		assertSame(listener, panner.listener);
		panner.setPosition(3f, 4f, 0f);
		assertEquals(3f, panner.x, 0.0001f);
		assertEquals(4f, panner.y, 0.0001f);
		assertEquals(0f, panner.z, 0.0001f);
		panner.setDistances(5f, 2f);
		assertEquals(5f, panner.maxDistance, 0.0001f);
		assertEquals(2f, panner.refDistance, 0.0001f);
		assertEquals(25f, panner.maxDistanceSq, 0.0001f);
		assertTrue(panner.isWithinListenerDistance());
		panner.setPosition(3f, 4f, 1f);
		assertFalse(panner.isWithinListenerDistance());
		panner.connect(null);
	}

	@Test
	public void audioContextSwitchesRunningStateAndPannerVariants() {
		final Listener listener = Listener.DO_NOTHING;
		final AudioContext context = new AudioContext(listener, null);
		assertSame(listener, context.listener);
		assertNull(context.destination);
		assertFalse(context.isRunning());
		context.resume();
		assertTrue(context.isRunning());
		context.suspend();
		assertFalse(context.isRunning());
		assertTrue(context.createPanner() instanceof AudioContextAudioPanner2);
		assertTrue(context.createPanner(true) instanceof AudioContextAudioPanner2);
		assertTrue(context.createPanner(false) instanceof AudioContextAudioPanner1);
		assertTrue(context.createPanner(false).isWithinListenerDistance());
		assertNotNull(context.createBufferSource());
	}
}
