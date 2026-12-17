package com.hiveworkshop.json;

/** 职责：提供结果可控的 JSONString 实现，用于验证自定义序列化与失败原因分支。 */
public class NamedJsonString implements JSONString {
	private final String text;
	private final boolean throwing;

	public NamedJsonString(final String text, final boolean throwing) {
		this.text = text;
		this.throwing = throwing;
	}

	@Override
	public String toJSONString() {
		if (this.throwing) {
			throw new IllegalStateException("serialization failed");
		}
		return this.text;
	}
}
