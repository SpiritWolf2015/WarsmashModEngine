package com.etheller.interpreter.ast.type;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;

import com.etheller.interpreter.ast.function.JassParameter;
import com.etheller.interpreter.ast.scope.DefaultScope;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.value.JassType;

import org.junit.jupiter.api.Test;

/** 职责：验证字面量类型 token 的解析与形参反向转换。 */
public class LiteralJassTypeTokenTest {

	@Test
	public void resolveReturnsLiteralType() {
		final LiteralJassTypeToken token = new LiteralJassTypeToken(JassType.REAL);
		assertSame(JassType.REAL, token.resolve(new DefaultScope(new GlobalScope())));
	}

	@Test
	public void unresolveOfEmptyListIsEmpty() {
		assertTrue(LiteralJassTypeToken.unresolve(
				Collections.<JassParameter>emptyList()).isEmpty());
	}
}
