package com.etheller.warsmash.viewer5;

import java.io.InputStream;

import com.etheller.warsmash.common.LoadGenericCallback;

/** 职责：为通用资源加载装配提供可控结果与失败分支的具名回调。 */
public class FixedLoadGenericCallback implements LoadGenericCallback {

	private final boolean failing;
	private int callCount;

	public FixedLoadGenericCallback(final boolean failing) {
		this.failing = failing;
	}

	public int getCallCount() {
		return this.callCount;
	}

	@Override
	public Object call(final InputStream data) {
		this.callCount++;
		if (this.failing) {
			throw new IllegalStateException("fixed callback failure");
		}
		return "loaded";
	}
}
