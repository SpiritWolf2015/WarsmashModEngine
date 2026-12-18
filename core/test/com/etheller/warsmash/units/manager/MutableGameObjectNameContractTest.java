package com.etheller.warsmash.units.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：用内存元数据验证可变游戏对象名称回退、引号处理、战役名与旧名的可观察结果。 */
public class MutableGameObjectNameContractTest {

	private static final War3ID HFOO = War3ID.fromString("hfoo");
	private static final War3ID UNAM = War3ID.fromString("unam");

	private static MutableObjectDataMutableGameObject unit(final MutableObjectDataFixture fixture) {
		final Element suffixMeta = new Element("unsf", fixture.meta);
		suffixMeta.setField("field", "EditorSuffix");
		suffixMeta.setField("index", "-1");
		suffixMeta.setField("repeat", "0");
		suffixMeta.setField("appendIndex", "");
		suffixMeta.setField("data", "0");
		suffixMeta.setField("changeFlags", "");
		suffixMeta.setField("type", "string");
		fixture.meta.put("unsf", suffixMeta);
		return fixture.data.get(HFOO);
	}

	@Test
	public void defaultNameAndLegacyNameUseAlias() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		final MutableObjectDataMutableGameObject unit = unit(fixture);
		assertEquals("Footman", unit.getName());
		assertEquals("custom_hfoo", unit.getLegacyName());
		assertEquals("hfoo (Footman)", MutableObjectData.getDisplayAsRawDataName(unit));
	}

	@Test
	public void editorSuffixIsAppendedWithSpacing() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		final MutableObjectDataMutableGameObject unit = unit(fixture);
		fixture.source.get("hfoo").setField("EditorSuffix", "of Stormwind");
		assertEquals("Footman of Stormwind", unit.getName());
		fixture.source.get("hfoo").setField("EditorSuffix", " the Brave");
		assertEquals("Footman the Brave", unit.getName());
		fixture.source.get("hfoo").setField("EditorSuffix", "_");
		assertEquals("Footman", unit.getName());
	}

	@Test
	public void quotedOrMultiWordNamesAreNormalized() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		final MutableObjectDataMutableGameObject unit = unit(fixture);
		unit.setField(UNAM, 0, "\"Footman The Brave\"");
		assertEquals("Footman The Brave", unit.getName());
		unit.setField(UNAM, 0, "Footman The Brave");
		assertEquals("Footman The Brave", unit.getName());
		unit.setField(UNAM, 0, "Footman");
		assertEquals("Footman", unit.getName());
	}
}
