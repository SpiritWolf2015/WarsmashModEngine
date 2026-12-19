package com.etheller.warsmash.viewer5.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/** 职责：验证资源处理器构造参数值对象的字段往返。 */
public class ResourceHandlerConstructionParamsContractTest {

	@Test
	public void constructorAndGettersRoundTrip() {
		final String fetchUrl = "fetch://url";
		final ResourceHandlerConstructionParams params = new ResourceHandlerConstructionParams(null, null, "mdx", null,
				fetchUrl);
		assertNull(params.getViewer());
		assertNull(params.getHandler());
		assertNull(params.getPathSolver());
		assertEquals("mdx", params.getExtension());
		assertEquals("fetch://url", params.getFetchUrl());
		assertEquals("mdx", params.extension);
		assertSame(params.fetchUrl, params.getFetchUrl());
	}
}
