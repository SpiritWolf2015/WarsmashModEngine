package com.etheller.warsmash.viewer5;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;

import org.junit.jupiter.api.Test;

/** 职责：验证通用资源构造字段与 loadData 成功/失败两条路径的可观察状态。 */
public class ResourceLoadContractTest {

	@Test
	public void successfulLoadSetsLoadedOkAndCallbackData() {
		final FixedLoadGenericCallback callback = new FixedLoadGenericCallback(false);
		final GenericResource resource = new GenericResource(null, "blp", null, "Textures\\foot.blp", callback);
		assertNull(resource.viewer);
		assertNull(resource.pathSolver);
		assertNull(resource.solverParams);
		assertEquals("blp", resource.extension);
		assertEquals("Textures\\foot.blp", resource.fetchUrl);
		assertFalse(resource.ok);
		assertFalse(resource.loaded);
		resource.loadData(new ByteArrayInputStream(new byte[] { 1 }), null);
		assertTrue(resource.loaded);
		assertTrue(resource.ok);
		assertEquals("loaded", resource.data);
		assertEquals(1, callback.getCallCount());
	}

	@Test
	public void failingLoadKeepsOkFalseAndReportsThroughErrorPath() {
		final FixedLoadGenericCallback callback = new FixedLoadGenericCallback(true);
		final GenericResource resource = new GenericResource(null, "mdx", null, "units\\foot.mdx", callback);
		resource.loadData(new ByteArrayInputStream(new byte[] { 2 }), null);
		assertTrue(resource.loaded);
		assertFalse(resource.ok);
		assertNull(resource.data);
		assertEquals(1, callback.getCallCount());
	}
}
