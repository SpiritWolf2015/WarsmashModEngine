package com.hiveworkshop.json;

/** 职责：为 JSONString 写出分支装配提供返回 null 的具名 JSON 字符串。 */
public class NullJsonString implements JSONString {

	@Override
	public String toJSONString() {
		return null;
	}

	@Override
	public String toString() {
		return "null-json-string";
	}
}
