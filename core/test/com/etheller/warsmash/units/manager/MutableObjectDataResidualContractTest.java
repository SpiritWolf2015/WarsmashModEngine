package com.etheller.warsmash.units.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;

import com.etheller.warsmash.datasources.MemoryDataSource;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WorldEditStrings;

import org.junit.jupiter.api.Test;

/** 职责：验证名称字符串解析、默认编辑器 ID 进位与选中对象复制的残余分支。 */
public class MutableObjectDataResidualContractTest {

	private static WorldEditStrings strings() {
		final MemoryDataSource source = new MemoryDataSource();
		final String content = "WESTRING_FOOTMAN=Footman\n" + "WESTRING_SUFFIX=of Stormwind\n"
				+ "WESTRING_UNKNOWN=Unknown\n";
		source.put("UI\\WorldEditGameStrings.txt", content.getBytes(StandardCharsets.UTF_8));
		return new WorldEditStrings(source);
	}

	@Test
	public void westRingNamesAreResolvedDuringConstruction() {
		final DataTable source = new DataTable(StringBundle.EMPTY);
		final Element unit = new Element("hfoo", source);
		unit.setField("Name", "WESTRING_FOOTMAN");
		unit.setField("EditorSuffix", "WESTRING_SUFFIX");
		source.put("hfoo", unit);
		final MutableObjectData data = new MutableObjectData(strings(),
				MutableObjectDataWorldEditorDataType.UNITS, source, new DataTable(StringBundle.EMPTY),
				new War3ObjectDataChangeset());
		assertEquals("Footman", unit.getField("Name"));
		assertEquals("of Stormwind", unit.getField("EditorSuffix"));
		assertEquals("Footman", data.get(War3ID.fromString("hfoo")).readSLKTag("Name"));
	}

	@Test
	public void westRingNameWithSpacesIsSplitAndResolved() {
		final DataTable source = new DataTable(StringBundle.EMPTY);
		final Element unit = new Element("hfoo", source);
		unit.setField("Name", "WESTRING_FOOTMAN WESTRING_SUFFIX");
		source.put("hfoo", unit);
		new MutableObjectData(strings(), MutableObjectDataWorldEditorDataType.UNITS, source,
				new DataTable(StringBundle.EMPTY), new War3ObjectDataChangeset());
		assertEquals("Footman of Stormwind", unit.getField("Name"));
	}

	@Test
	public void nextEditorIdCarriesBeyondZ() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		fixture.source.put("h00Z", new Element("h00Z", fixture.source));
		fixture.source.put("h0ZZ", new Element("h0ZZ", fixture.source));
		fixture.source.put("hZZZ", new Element("hZZZ", fixture.source));
		assertEquals(War3ID.fromString("h000"), fixture.data.getNextDefaultEditorId(War3ID.fromString("h00/")));
		assertEquals("h010", fixture.data.getNextDefaultEditorId(War3ID.fromString("h00Z")).asStringValue());
		assertEquals("h100", fixture.data.getNextDefaultEditorId(War3ID.fromString("h0ZZ")).asStringValue());
		assertEquals("i000", fixture.data.getNextDefaultEditorId(War3ID.fromString("hZZZ")).asStringValue());
	}
}
