package com.etheller.interpreter.ast.util;

import com.etheller.interpreter.ast.value.StructJassValue;

/** 职责：为值转换测试提供具名的可扩展句柄记录器，记录结构体值设置次数。 */
public class TestExtensibleHandle extends CExtensibleHandleAbstract {

	private int setCalls;

	@Override
	public void setStructValue(final StructJassValue value) {
		super.setStructValue(value);
		this.setCalls++;
	}

	public int getSetCalls() {
		return this.setCalls;
	}
}
