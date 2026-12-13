package com.etheller.interpreter.ast.function;

import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Collections;

import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.value.JassType;
import com.etheller.interpreter.ast.value.JassValue;

import org.junit.jupiter.api.Test;

/** 职责：验证未注册 native 的默认实现返回声明类型零值。 */
public class DefaultNativeFunctionTest {

	@Test
	public void callReturnsTypeNullValue() {
		final DefaultNativeFunction function = new DefaultNativeFunction(JassType.INTEGER);
		final JassValue value = function.call(Collections.emptyList(), new GlobalScope(),
				TriggerExecutionScope.EMPTY);
		assertSame(JassType.INTEGER.getNullValue(), value);
	}
}
