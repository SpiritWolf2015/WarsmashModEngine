package com.etheller.warsmash.units.custom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：用内存集合与文本流验证变更值对象、映射与 WTS 字符串表的往返、默认值与回调次数。 */
public class ObjectMapValueObjectContractTest {

	@Test
	public void changeCopiesEveryField() {
		final Change source = new Change();
		source.setId(War3ID.fromString("unam"));
		source.setVartype(3);
		source.setLevel(2);
		source.setDataptr(9);
		source.setLongval(7);
		source.setRealval(1.5f);
		source.setStrval("Footman");
		source.setBoolval(true);
		source.setJunkDNA(War3ID.fromString("junk"));

		final Change copy = new Change();
		copy.copyFrom(source);
		assertChangeFields(source, copy);
		assertChangeFields(source, source.clone());
		assertNull(new Change().getId());
		assertEquals(0, new Change().getLongval());
		assertFalse(new Change().isBoolval());
	}

	private void assertChangeFields(final Change expected, final Change actual) {
		assertEquals(expected.getId(), actual.getId());
		assertEquals(expected.getVartype(), actual.getVartype());
		assertEquals(expected.getLevel(), actual.getLevel());
		assertEquals(expected.getDataptr(), actual.getDataptr());
		assertEquals(expected.getLongval(), actual.getLongval());
		assertEquals(expected.getRealval(), actual.getRealval(), 0f);
		assertEquals(expected.getStrval(), actual.getStrval());
		assertEquals(expected.isBoolval(), actual.isBoolval());
		assertEquals(expected.getJunkDNA(), actual.getJunkDNA());
	}

	@Test
	public void changeMapAddsDeletesAndIterates() {
		final ChangeMap map = new ChangeMap();
		final War3ID field = War3ID.fromString("unam");
		final Change first = new Change();
		first.setLongval(1);
		final Change second = new Change();
		second.setLongval(2);
		map.add(field, first);
		assertSame(first, map.get(field).get(0));
		final List<Change> batch = new ArrayList<>();
		batch.add(second);
		map.add(field, batch);
		assertEquals(2, map.get(field).size());
		assertEquals(1, map.size());

		int visited = 0;
		for (final Map.Entry<War3ID, List<Change>> entry : map) {
			visited += entry.getValue().size();
			assertEquals(field, entry.getKey());
		}
		assertEquals(2, visited);

		map.delete(field, first);
		assertEquals(1, map.get(field).size());
		map.delete(field, second);
		assertNull(map.get(field));
		assertEquals(0, map.size());
		map.add(field, first);
		map.delete(War3ID.fromString("othr"), first);
		assertEquals(1, map.size());
		map.clear();
		assertEquals(0, map.size());
	}

	@Test
	public void objectMapKeepsCaseInsensitiveKeysAndClones() {
		final ObjectMap map = new ObjectMap();
		final War3ID key = War3ID.fromString("HFOO");
		final ObjectDataChangeEntry entry = new ObjectDataChangeEntry(key, new War3ID(0));
		assertNull(map.put(key, entry));
		assertSame(entry, map.get(key));
		assertTrue(map.containsKey(key));
		assertFalse(map.containsKey(War3ID.fromString("hbar")));
		assertTrue(map.containsKeyCaseInsensitive(War3ID.fromString("hfoo")));
		assertFalse(map.containsKeyCaseInsensitive(War3ID.fromString("hbar")));
		assertTrue(map.containsValue(entry));
		assertEquals(1, map.values().size());
		assertEquals(1, map.entrySet().size());
		assertEquals(1, map.keySet().size());
		assertEquals(1, map.size());

		int visited = 0;
		for (final Map.Entry<War3ID, ObjectDataChangeEntry> current : map) {
			visited += 1;
			assertEquals(key, current.getKey());
		}
		assertEquals(1, visited);

		final ObjectMapRecorder recorder = new ObjectMapRecorder();
		map.forEach(recorder);
		assertEquals(1, recorder.getCount());
		assertEquals(key, recorder.getKey(0));
		assertSame(entry, recorder.getValue(0));

		final ObjectMap clone = map.clone();
		assertEquals(1, clone.size());
		assertSame(entry, clone.get(key));
		assertTrue(clone.containsKeyCaseInsensitive(War3ID.fromString("hfoo")));
		assertSame(entry, map.remove(key));
		assertNull(map.get(key));
		assertFalse(map.containsKeyCaseInsensitive(War3ID.fromString("hfoo")));
		assertEquals(1, clone.size());
		map.put(key, entry);
		map.clear();
		assertEquals(0, map.size());
	}

	@Test
	public void objectDataChangeEntryClonesIdsAndChangeLists() {
		final ObjectDataChangeEntry entry = new ObjectDataChangeEntry(War3ID.fromString("hfoo"),
				War3ID.fromString("hfo1"));
		final War3ID field = War3ID.fromString("unam");
		final Change change = new Change();
		change.setLongval(7);
		entry.getChanges().add(field, change);
		final ObjectDataChangeEntry copy = entry.clone();
		assertEquals(entry.getOldId(), copy.getOldId());
		assertEquals(entry.getNewId(), copy.getNewId());
		assertSame(change, copy.getChanges().get(field).get(0));
		entry.setOldId(War3ID.fromString("hpea"));
		entry.setNewId(War3ID.fromString("hpe2"));
		assertEquals("hpea", entry.getOldId().asStringValue());
		assertEquals("hpe2", entry.getNewId().asStringValue());
		assertEquals("hfoo", copy.getOldId().asStringValue());
	}

	@Test
	public void wtsFileParsesInMemoryStringsAndBom() throws Exception {
		final String text = "STRING 7\n{\nFootman\nDefend\n}\nSTRING 8\n{\nPeasant\n}\n";
		final WTSFile file = new WTSFile(
				new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
		assertEquals("Footman\nDefend", file.get(7));
		assertEquals("Peasant", file.get(8));
		assertNull(file.get(9));
		assertEquals("TRIGSTR_42", WTS.DO_NOTHING.get(42));
		assertEquals("TRIGSTR_42", new WTSAnon201().get(42));

		final byte[] head = { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF };
		final byte[] body = "STRING 3\n{\nHello\n}\n".getBytes(StandardCharsets.UTF_8);
		final byte[] joined = new byte[head.length + body.length];
		System.arraycopy(head, 0, joined, 0, head.length);
		System.arraycopy(body, 0, joined, head.length, body.length);
		assertEquals("Hello", new WTSFile(new ByteArrayInputStream(joined)).get(3));
	}
}
