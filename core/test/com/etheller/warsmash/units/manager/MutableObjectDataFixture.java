package com.etheller.warsmash.units.manager;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.etheller.warsmash.util.StringBundle;

/** 职责：为可变单位数据测试装配内存 SLK 表、元数据表与变更集。 */
public class MutableObjectDataFixture {

	public final DataTable source;
	public final DataTable meta;
	public final War3ObjectDataChangeset changeset;
	public final MutableObjectData data;

	public MutableObjectDataFixture() {
		this.source = new DataTable(StringBundle.EMPTY);
		final Element unit = new Element("hfoo", this.source);
		unit.setField("Name", "Footman");
		unit.setField("EditorSuffix", "");
		unit.setField("Goldcost", "100");
		unit.setField("Realval", "1.5");
		unit.setField("Unrealval", "0.25");
		unit.setField("Intval", "3");
		unit.setField("Boolval", "1");
		unit.setField("isbldg", "0");
		unit.setField("race", "human");
		unit.setField("special", "0");
		this.source.put("hfoo", unit);
		this.meta = new DataTable(StringBundle.EMPTY);
		metaField("unam", "Name", "t", "string");
		metaField("ugol", "Goldcost", "m", "string");
		metaField("ufit", "Icon", "i", "string");
		metaField("ubdg", "isbldg", "", "string");
		metaField("urea", "Realval", "", "real");
		metaField("uunr", "Unrealval", "", "unreal");
		metaField("uint", "Intval", "", "string");
		metaField("uboo", "Boolval", "", "string");
		metaField("utra", "Tech", "", "string");
		this.changeset = new War3ObjectDataChangeset();
		this.data = new MutableObjectData(null, MutableObjectDataWorldEditorDataType.UNITS,
				this.source, this.meta, this.changeset);
	}

	private void metaField(final String id, final String field, final String changeFlags, final String type) {
		final Element element = new Element(id, this.meta);
		element.setField("field", field);
		element.setField("index", "-1");
		element.setField("repeat", "0");
		element.setField("appendIndex", "");
		element.setField("data", "0");
		element.setField("changeFlags", changeFlags);
		element.setField("type", type);
		element.setField("slk", "UnitUI");
		this.meta.put(id, element);
	}
}
