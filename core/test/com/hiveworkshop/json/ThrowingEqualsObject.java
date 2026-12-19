package com.hiveworkshop.json;

/** 职责：为相似性判定的异常回退分支提供 equals 即失败的具名对象。 */
public class ThrowingEqualsObject {

	@Override
	public boolean equals(final Object other) {
		throw new IllegalStateException("equals failed");
	}

	@Override
	public int hashCode() {
		return 1;
	}
}
