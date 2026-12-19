package com.hiveworkshop.json;

/** 职责：为 JSONObject 注解层级装配提供带注解的接口 getter。 */
public interface JsonAnnotatedInterface {

	@JSONPropertyName("fromInterface")
	String getInterfaceValue();

	@JSONPropertyIgnore
	String getIgnored();
}
