package com.etheller.interpreter.ast.function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.etheller.interpreter.ast.definition.JassParameterDefinition;
import com.etheller.interpreter.ast.scope.DefaultScope;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.type.LiteralJassTypeToken;
import com.etheller.interpreter.ast.value.JassType;

import org.junit.jupiter.api.Test;

/** 职责：验证 JASS 形参定义解析后的类型与标识符。 */
public class JassParameterDefinitionTest {

	@Test
	public void resolveKeepsTypeAndIdentifier() {
		final JassParameterDefinition definition = new JassParameterDefinition(
				new LiteralJassTypeToken(JassType.INTEGER), "whichUnit");
		assertEquals("whichUnit", definition.getIdentifier());
		assertNotNull(definition.getTypeToken());
		final JassParameter parameter = definition.resolve(new DefaultScope(new GlobalScope()));
		assertEquals("whichUnit", parameter.getIdentifier());
		assertSame(JassType.INTEGER, parameter.getType());
	}
}
