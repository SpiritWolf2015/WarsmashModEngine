package com.etheller.warsmash.units.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：用 ABILITIES 内存装配验证 SLK 标签读取的 Data 分派、回退与类型化读取。 */
public class MutableObjectDataSlkTagContractTest {

	private static final War3ID A000 = War3ID.fromString("A000");

	@Test
	public void dataTagsDispatchThroughUseSpecificMeta() {
		final AbilitiesObjectDataFixture fixture = new AbilitiesObjectDataFixture();
		final MutableObjectDataMutableGameObject ability = fixture.data.get(A000);
		assertNotNull(ability);
		assertEquals("100", ability.readSLKTag("DataA1"));
		assertEquals(100, ability.readSLKTagInt("DataA1"));
		assertEquals(100f, ability.readSLKTagFloat("DataA1"), 0.0001f);
		assertFalse(ability.readSLKTagBoolean("DataA1"));
	}

	@Test
	public void metaNameAndUnknownKeysFallBackToParentFields() {
		final AbilitiesObjectDataFixture fixture = new AbilitiesObjectDataFixture();
		final MutableObjectDataMutableGameObject ability = fixture.data.get(A000);
		assertEquals("100", ability.readSLKTag("data"));
		assertEquals("Fireball", ability.readSLKTag("Name"));
		assertEquals("", ability.readSLKTag("Unknown"));
		assertEquals(0, ability.readSLKTagInt("Unknown"));
		assertTrue(Float.isNaN(ability.readSLKTagFloat("Unknown")));
	}

	@Test
	public void codeAndFieldStringFallbacksAreObservable() {
		final AbilitiesObjectDataFixture fixture = new AbilitiesObjectDataFixture();
		final MutableObjectDataMutableGameObject ability = fixture.data.get(A000);
		assertEquals(A000, ability.getAlias());
		assertEquals(A000, ability.getCode());
		assertEquals("100", ability.getFieldAsString(War3ID.fromString("adam"), 1));
	}
}
