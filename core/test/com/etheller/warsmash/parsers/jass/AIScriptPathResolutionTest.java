package com.etheller.warsmash.parsers.jass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.etheller.warsmash.datasources.MemoryDataSource;
import org.junit.jupiter.api.Test;

/** 职责：验证 melee AI 脚本清单的完整路径命中、基名回退与缺失时不抛异常。 */
public class AIScriptPathResolutionTest {

	@Test
	public void resolvesFullPathHit() {
		final MemoryDataSource source = new MemoryDataSource();
		source.put("Scripts\\common.ai", new byte[] { 1 });
		assertEquals("Scripts\\common.ai", Jass2.resolveAIScriptPath(source, "Scripts\\common.ai"));
	}

	@Test
	public void fallsBackToBaseName() {
		final MemoryDataSource source = new MemoryDataSource();
		source.put("common.ai", new byte[] { 1 });
		assertEquals("common.ai", Jass2.resolveAIScriptPath(source, "Scripts\\common.ai"));
	}

	@Test
	public void reportsMissingWithoutThrowing() {
		final MemoryDataSource source = new MemoryDataSource();
		assertNull(Jass2.resolveAIScriptPath(source, "Scripts\\common.ai"));
	}
}
