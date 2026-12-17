package com.hiveworkshop.json;

/** 职责：提供字符串形式不是合法 JSON 数字的 Number，用于验证写出器按字符串引用的分支。 */
public class FractionNumber extends Number {
	@Override
	public int intValue() {
		return 0;
	}

	@Override
	public long longValue() {
		return 0L;
	}

	@Override
	public float floatValue() {
		return 0f;
	}

	@Override
	public double doubleValue() {
		return 0.0;
	}

	@Override
	public String toString() {
		return "1/2";
	}
}
