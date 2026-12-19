package com.hiveworkshop.json;

/** 职责：为 JSONObject 注解层级装配提供带注解的父类 getter。 */
public class JsonAnnotatedBase {

	@JSONPropertyName("fromBase")
	public String getBaseValue() {
		return "base";
	}

	@JSONPropertyIgnore
	public String getBaseIgnored() {
		return "hidden";
	}
}
