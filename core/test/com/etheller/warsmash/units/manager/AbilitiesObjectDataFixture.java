package com.etheller.warsmash.units.manager;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.etheller.warsmash.util.StringBundle;

/** 职责：为 ABILITIES 类型的可变对象数据测试装配内存 SLK 表与 useSpecific 元数据。 */
public class AbilitiesObjectDataFixture {

	public final DataTable source;
	public final DataTable meta;
	public final War3ObjectDataChangeset changeset;
	public final MutableObjectData data;

	public AbilitiesObjectDataFixture() {
		this.source = new DataTable(StringBundle.EMPTY);
		final Element ability = new Element("A000", this.source);
		ability.setField("Name", "Fireball");
		ability.setField("EditorSuffix", "");
		ability.setField("data", "100");
		ability.setField("code", "A000");
		this.source.put("A000", ability);
		this.meta = new DataTable(StringBundle.EMPTY);
		final Element dataMeta = new Element("adam", this.meta);
		dataMeta.setField("field", "data");
		dataMeta.setField("useSpecific", "A000");
		dataMeta.setField("index", "1");
		dataMeta.setField("repeat", "0");
		dataMeta.setField("appendIndex", "");
		dataMeta.setField("data", "0");
		dataMeta.setField("changeFlags", "");
		dataMeta.setField("type", "string");
		this.meta.put("adam", dataMeta);
		this.changeset = new War3ObjectDataChangeset();
		this.data = new MutableObjectData(null, MutableObjectDataWorldEditorDataType.ABILITIES,
				this.source, this.meta, this.changeset);
	}
}
