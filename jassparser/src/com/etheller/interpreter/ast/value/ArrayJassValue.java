package com.etheller.interpreter.ast.value;

import java.util.Arrays;

import com.etheller.interpreter.ast.debug.JassException;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.util.JassSettings;
import com.etheller.interpreter.ast.value.visitor.JassTypeGettingValueVisitor;

public class ArrayJassValue implements JassValue {
	private final JassValue[] data = new JassValue[JassSettings.MAX_ARRAY_SIZE];
	private final ArrayJassType type;

	public ArrayJassValue(final ArrayJassType type) {
		this.type = type;
		final JassType primitiveType = this.type.getPrimitiveType();

		// 一些基本类型的默认值……按理说用户脚本
		// 本就该做这件事，所以以后为性能也许可以去掉，
		// but at the moment it's only a cost when we create a new array (local array)
		// 这种情况很少见。总之，预分配大小为 8192 的数组非常愚蠢。
		if (primitiveType == JassType.INTEGER) {
			Arrays.fill(this.data, IntegerJassValue.ZERO);
		}
		else if (primitiveType == JassType.REAL) {
			Arrays.fill(this.data, RealJassValue.ZERO);
		}
		else if (primitiveType == JassType.BOOLEAN) {
			Arrays.fill(this.data, BooleanJassValue.FALSE);
		}
	}

	@Override
	public <TYPE> TYPE visit(final JassValueVisitor<TYPE> visitor) {
		return visitor.accept(this);
	}

	public void set(final GlobalScope globalScope, final int index, JassValue value) {
		final JassType primitiveType = this.type.getPrimitiveType();
		if (value == null) {
			if (primitiveType.isNullable()) {
				value = primitiveType.getNullValue();
			}
			else {
				throw new IllegalStateException(
						"Attempted to set " + this.type.getName() + " to null in array at index " + index + "!");
			}
		}
		final JassType valueType = value.visit(JassTypeGettingValueVisitor.getInstance());
		if (!primitiveType.isAssignableFrom(valueType)) {
			throw new IllegalStateException("Illegal type for assignment to " + primitiveType.getName() + " array: "
					+ (valueType == null ? "null" : valueType.getName()));
		}
		if (index >= this.data.length) {
			throw new JassException(globalScope, "Max jass array size exceeded",
					new ArrayIndexOutOfBoundsException(index));
		}
		this.data[index] = value;
	}

	public JassValue get(final int index) {
		return this.data[index];
	}

	public ArrayJassType getType() {
		return this.type;
	}

}
