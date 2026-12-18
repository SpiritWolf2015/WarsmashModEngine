package com.hiveworkshop.json;

import java.io.StringReader;

/** 职责：为 JSONObject 的 bean 反射装配提供结果可控的公开字段、getter 与注解组合。 */
public class JsonBeanFixture {

	public int visible = 5;

	private final String name;
	private final boolean ready;

	public JsonBeanFixture(final String name, final boolean ready) {
		this.name = name;
		this.ready = ready;
	}

	public String getName() {
		return this.name;
	}

	public boolean isReady() {
		return this.ready;
	}

	@JSONPropertyName("renamed")
	public String getAlias() {
		return "alias";
	}

	@JSONPropertyIgnore
	public String getHidden() {
		return "hidden";
	}

	public StringReader getResource() {
		return new StringReader("resource");
	}
}
