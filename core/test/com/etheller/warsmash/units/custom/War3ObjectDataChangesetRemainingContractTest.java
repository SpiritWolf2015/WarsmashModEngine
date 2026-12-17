package com.etheller.warsmash.units.custom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import com.etheller.warsmash.util.War3ID;
import com.google.common.io.LittleEndianDataInputStream;
import com.google.common.io.LittleEndianDataOutputStream;

import org.junit.jupiter.api.Test;

/** 职责：用内存小端流验证变更集的变量类型分派、扩展字段、合并碰撞、重命名与 WTS 内联边界。 */
public class War3ObjectDataChangesetRemainingContractTest {

	private static LittleEndianDataInputStream input(final ByteArrayOutputStream bytes) {
		return new LittleEndianDataInputStream(new ByteArrayInputStream(bytes.toByteArray()));
	}

	private static Change change(final String id, final int vartype) {
		final Change change = new Change();
		change.setId(War3ID.fromString(id));
		change.setVartype(vartype);
		return change;
	}

	private static ObjectDataChangeEntry entry(final String oldId, final String newId) {
		return new ObjectDataChangeEntry(War3ID.fromString(oldId), War3ID.fromString(newId));
	}

	private static ByteArrayOutputStream save(final War3ObjectDataChangeset changeset) throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		assertTrue(changeset.save(out, false));
		out.flush();
		return bytes;
	}

	@Test
	public void variableTypeAndKindDispatchCoverEquivalenceClasses() {
		final War3ObjectDataChangeset changeset = new War3ObjectDataChangeset();
		assertEquals(0, changeset.getvartype("int"));
		assertEquals(0, changeset.getvartype("bool"));
		assertEquals(1, changeset.getvartype("real"));
		assertEquals(2, changeset.getvartype("unreal"));
		assertEquals(3, changeset.getvartype("string"));
		assertTrue(changeset.detectKind(War3ID.fromString("hfoo")));
		assertEquals('u', changeset.kind);
		assertTrue(changeset.detectKind(War3ID.fromString("A000")));
		assertEquals('u', changeset.kind);
		assertTrue(changeset.detectKind(War3ID.fromString("f000")));
		assertEquals('h', changeset.kind);
		assertTrue(changeset.detectKind(War3ID.fromString("i000")));
		assertEquals('t', changeset.kind);
		assertTrue(changeset.detectKind(War3ID.fromString("g000")));
		assertEquals('q', changeset.kind);
		assertTrue(changeset.detectKind(War3ID.fromString("b000")));
		assertEquals('b', changeset.kind);
		assertTrue(changeset.detectKind(War3ID.fromString("z000")));
		assertEquals('u', changeset.kind);
	}

	@Test
	public void allVariableTypesRoundTripThroughMemoryStreams() throws Exception {
		final War3ObjectDataChangeset original = new War3ObjectDataChangeset();
		final War3ID unitId = War3ID.fromString("hfoo");
		final ObjectDataChangeEntry entry = entry("hfoo", "0000");
		final Change intChange = change("ubpx", War3ObjectDataChangeset.VAR_TYPE_INT);
		intChange.setLongval(7);
		entry.getChanges().add(intChange.getId(), intChange);
		final Change realChange = change("urpx", War3ObjectDataChangeset.VAR_TYPE_REAL);
		realChange.setRealval(2.5f);
		entry.getChanges().add(realChange.getId(), realChange);
		final Change unrealChange = change("uarm", War3ObjectDataChangeset.VAR_TYPE_UNREAL);
		unrealChange.setRealval(0.25f);
		entry.getChanges().add(unrealChange.getId(), unrealChange);
		final Change stringChange = change("unam", War3ObjectDataChangeset.VAR_TYPE_STRING);
		stringChange.setStrval("Footman");
		entry.getChanges().add(stringChange.getId(), stringChange);
		final Change boolChange = change("ubdg", War3ObjectDataChangeset.VAR_TYPE_BOOLEAN);
		boolChange.setBoolval(true);
		entry.getChanges().add(boolChange.getId(), boolChange);
		original.getOriginal().put(unitId, entry);

		final War3ObjectDataChangeset loaded = new War3ObjectDataChangeset();
		assertTrue(loaded.load(input(save(original)), WTS.DO_NOTHING, false));
		final ObjectDataChangeEntry loadedEntry = loaded.getOriginal().get(unitId);
		assertNotNull(loadedEntry);
		assertEquals(7, loadedEntry.getChanges().get(War3ID.fromString("ubpx")).get(0).getLongval());
		assertEquals(2.5f, loadedEntry.getChanges().get(War3ID.fromString("urpx")).get(0).getRealval(), 0f);
		assertEquals(0.25f, loadedEntry.getChanges().get(War3ID.fromString("uarm")).get(0).getRealval(), 0f);
		assertEquals("Footman", loadedEntry.getChanges().get(War3ID.fromString("unam")).get(0).getStrval());
		assertTrue(loadedEntry.getChanges().get(War3ID.fromString("ubdg")).get(0).isBoolval());
	}

	@Test
	public void extendedKindWritesLevelAndDataPointer() throws Exception {
		final War3ObjectDataChangeset original = new War3ObjectDataChangeset('a');
		assertTrue(original.extended());
		final ObjectDataChangeEntry entry = entry("A000", "0000");
		final Change change = change("anam", War3ObjectDataChangeset.VAR_TYPE_INT);
		change.setLevel(2);
		change.setDataptr(3);
		change.setLongval(9);
		entry.getChanges().add(change.getId(), change);
		original.getOriginal().put(War3ID.fromString("A000"), entry);

		final War3ObjectDataChangeset loaded = new War3ObjectDataChangeset('a');
		assertTrue(loaded.load(input(save(original)), WTS.DO_NOTHING, false));
		final Change loadedChange = loaded.getOriginal().get(War3ID.fromString("A000")).getChanges()
				.get(War3ID.fromString("anam")).get(0);
		assertEquals(2, loadedChange.getLevel());
		assertEquals(3, loadedChange.getDataptr());
		assertEquals(9, loadedChange.getLongval());
	}

	@Test
	public void mergeCollisionHandlingKeepsChangesAndIds() {
		final War3ObjectDataChangeset target = new War3ObjectDataChangeset();
		final War3ID unitId = War3ID.fromString("hfoo");
		final ObjectDataChangeEntry targetEntry = entry("hfoo", "0000");
		final Change targetChange = change("unam", War3ObjectDataChangeset.VAR_TYPE_STRING);
		targetChange.setStrval("Footman");
		targetEntry.getChanges().add(targetChange.getId(), targetChange);
		target.getOriginal().put(unitId, targetEntry);

		final War3ObjectDataChangeset source = new War3ObjectDataChangeset();
		final ObjectDataChangeEntry sourceEntry = entry("hfoo", "0000");
		final Change sourceChange = change("unam", War3ObjectDataChangeset.VAR_TYPE_STRING);
		sourceChange.setStrval("Peasant");
		sourceEntry.getChanges().add(sourceChange.getId(), sourceChange);
		source.getOriginal().put(unitId, sourceEntry);

		target.merge(source, CollisionHandling.REPLACE);
		assertEquals("Peasant", target.getOriginal().get(unitId).getChanges()
				.get(War3ID.fromString("unam")).get(0).getStrval());
		target.merge(source, CollisionHandling.MERGE);
		assertEquals(1, target.getOriginal().size());
		final War3ObjectDataChangeset newIds = new War3ObjectDataChangeset();
		newIds.getOriginal().put(unitId, entry("hfoo", "0000"));
		newIds.merge(source, CollisionHandling.CREATE_NEW_ID);
		assertEquals(1, newIds.getCustom().size());
	}

	@Test
	public void renameIdsUpdatesNamesAndIds() {
		final War3ObjectDataChangeset changeset = new War3ObjectDataChangeset();
		final ObjectDataChangeEntry custom = entry("hfoo", "hfo1");
		final Change name = change("unam", War3ObjectDataChangeset.VAR_TYPE_STRING);
		name.setStrval("Footman::hpea");
		custom.getChanges().add(name.getId(), name);
		changeset.getCustom().put(War3ID.fromString("hfo1"), custom);
		changeset.renameIds();
		final War3ID renamed = War3ID.fromString("hpea");
		assertNotNull(changeset.getCustom().get(renamed));
		assertEquals("Footman", changeset.getCustom().get(renamed).getChanges()
				.get(War3ID.fromString("unam")).get(0).getStrval());
	}

	@Test
	public void generateWtsAndInlineWtsKeepBoundaryForms() throws Exception {
		final War3ObjectDataChangeset changeset = new War3ObjectDataChangeset();
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		try {
			changeset.save(new LittleEndianDataOutputStream(bytes), true);
			fail("Expected UnsupportedOperationException for WTS generation");
		}
		catch (final UnsupportedOperationException expected) {
			assertEquals("FAIL cannot generate WTS, needs more code", expected.getMessage());
		}
		final ObjectDataChangeEntry entry = entry("hfoo", "0000");
		final Change stringChange = change("unam", War3ObjectDataChangeset.VAR_TYPE_STRING);
		stringChange.setStrval("TRIGSTR_001");
		entry.getChanges().add(stringChange.getId(), stringChange);
		changeset.getOriginal().put(War3ID.fromString("hfoo"), entry);
		changeset.inlineWTS(WTS.DO_NOTHING);
		assertEquals("TRIGSTR_1", changeset.getOriginal().get(War3ID.fromString("hfoo")).getChanges()
				.get(War3ID.fromString("unam")).get(0).getStrval());
	}
}
