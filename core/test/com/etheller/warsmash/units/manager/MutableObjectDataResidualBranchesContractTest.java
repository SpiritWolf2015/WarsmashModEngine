package com.etheller.warsmash.units.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.ObjectDataChangeEntry;
import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：验证可变对象数据复制、查找与变更集合并的残余分派分支。 */
public class MutableObjectDataResidualBranchesContractTest {

	private static final War3ID HFOO = War3ID.fromString("hfoo");

	private static void addTechMeta(final MutableObjectDataFixture fixture) {
		final String[] ids = { "utra", "uupt", "ubui" };
		for (int i = 0; i < ids.length; i++) {
			final Element meta = new Element(ids[i], fixture.meta);
			meta.setField("field", "Tech" + i);
			meta.setField("index", "-1");
			meta.setField("repeat", "0");
			meta.setField("appendIndex", "");
			meta.setField("data", "0");
			meta.setField("changeFlags", "");
			meta.setField("type", "string");
			fixture.meta.put(ids[i], meta);
		}
	}

	@Test
	public void copySelectedObjectsHandlesOriginalAndCustomEntries() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		addTechMeta(fixture);
		fixture.changeset.getOriginal().put(HFOO, new ObjectDataChangeEntry(HFOO, HFOO));
		fixture.changeset.getCustom().put(War3ID.fromString("h001"),
				new ObjectDataChangeEntry(HFOO, War3ID.fromString("h001")));
		final List<MutableObjectDataMutableGameObject> objects = new ArrayList<>();
		objects.add(fixture.data.get(HFOO));
		objects.add(fixture.data.get(War3ID.fromString("h001")));
		final ObjectDataChangeEntry copied = fixture.data.copySelectedObjects(objects).getCustom()
				.get(War3ID.fromString("h000"));
		assertNotNull(copied);
		assertEquals(HFOO, copied.getOldId());
	}

	@Test
	public void getResolvesCustomOriginalAndUnknownParentEntries() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		fixture.changeset.getCustom().put(War3ID.fromString("hbar"),
				new ObjectDataChangeEntry(War3ID.fromString("xxxx"), War3ID.fromString("hbar")));
		fixture.changeset.getOriginal().put(War3ID.fromString("hbaz"),
				new ObjectDataChangeEntry(War3ID.fromString("xxxx"), War3ID.fromString("hbaz")));
		assertNotNull(fixture.data.get(War3ID.fromString("hbar")));
		assertNotNull(fixture.data.get(War3ID.fromString("hbaz")));
		assertSame(fixture.data.get(War3ID.fromString("hbar")), fixture.data.get(War3ID.fromString("hbar")));
		assertEquals(War3ID.fromString("xxxx"), fixture.data.get(War3ID.fromString("hbar")).getCode());
	}
}
