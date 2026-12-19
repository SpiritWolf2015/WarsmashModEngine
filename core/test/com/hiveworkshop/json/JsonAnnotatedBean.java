package com.hiveworkshop.json;

/** 职责：为 JSONObject 注解层级装配提供继承父类并实现接口的具体 bean。 */
public class JsonAnnotatedBean extends JsonAnnotatedBase implements JsonAnnotatedInterface {

	public int visible = 5;

	@Override
	public String getInterfaceValue() {
		return "iface";
	}

	@Override
	public String getIgnored() {
		return "ignored";
	}

	public String getOwnValue() {
		return "own";
	}

	public String getX() {
		return "single";
	}

	public String getlowerCase() {
		return "skipped";
	}

	public boolean isReady() {
		return true;
	}
}
