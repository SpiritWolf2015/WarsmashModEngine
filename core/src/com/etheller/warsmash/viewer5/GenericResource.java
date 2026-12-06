package com.etheller.warsmash.viewer5;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.InputStream;

import com.etheller.warsmash.common.LoadGenericCallback;

public final class GenericResource extends Resource {
	private static final Logger LOGGER = LogManager.getLogger(GenericResource.class);


	public Object data; // 待办：这大概行不通，只是我在用到该数据之前的
						// 临时构想
	private final LoadGenericCallback callback;

	public GenericResource(final ModelViewer viewer, final String extension, final PathSolver pathSolver,
			final String fetchUrl, final LoadGenericCallback callback) {
		super(viewer, extension, pathSolver, fetchUrl);
		this.callback = callback;
	}

	@Override
	protected void lateLoad() {

	}

	@Override
	protected void load(final InputStream src, final Object options) {
		this.data = this.callback.call(src);

	}

	@Override
	protected void error(final Exception e) {
		LOGGER.catching(e);
	}

}
