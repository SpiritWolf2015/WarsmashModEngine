package com.etheller.warsmash.units.manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.custom.ObjectDataChangeEntry;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：验证选中对象复制与变更集合并的内存装配结果和通知。 */
public class MutableObjectDataCopyContractTest {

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
	public void copySelectedObjectsCreatesNewCustomEntry() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		addTechMeta(fixture);
		final List<MutableObjectDataMutableGameObject> objects = new ArrayList<>();
		objects.add(fixture.data.get(HFOO));
		final War3ObjectDataChangeset copy = fixture.data.copySelectedObjects(objects);
		assertNotNull(copy);
		assertEquals(1, copy.getCustom().size());
		final ObjectDataChangeEntry entry = copy.getCustom().get(War3ID.fromString("h000"));
		assertNotNull(entry);
		assertEquals(HFOO, entry.getOldId());
		assertEquals(War3ID.fromString("h000"), entry.getNewId());
	}

	@Test
	public void mergeChangesetNotifiesObjectCreation() {
		final MutableObjectDataFixture fixture = new MutableObjectDataFixture();
		addTechMeta(fixture);
		final RecordingMutableObjectDataChangeListener listener = new RecordingMutableObjectDataChangeListener();
		fixture.data.addChangeListener(listener);
		final War3ObjectDataChangeset incoming = new War3ObjectDataChangeset();
		incoming.getCustom().put(War3ID.fromString("u001"),
				new ObjectDataChangeEntry(HFOO, War3ID.fromString("u001")));
		fixture.data.mergeChangset(incoming);
		assertEquals(1, listener.objectsCreatedCount);
		assertNotNull(fixture.data.get(War3ID.fromString("u000")));
	}
}
