package com.etheller.warsmash.units.custom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import com.etheller.warsmash.util.War3ID;
import com.google.common.io.LittleEndianDataInputStream;
import com.google.common.io.LittleEndianDataOutputStream;

import org.junit.jupiter.api.Test;

/** 职责：验证变更集的空集合初值、ID 边界、字段往返与内存流序列化往返。 */
public class War3ObjectDataChangesetTest {

	private static LittleEndianDataInputStream input(final ByteArrayOutputStream bytes) {
		return new LittleEndianDataInputStream(new ByteArrayInputStream(bytes.toByteArray()));
	}

	@Test
	public void defaultConstructorHasEmptyMaps() {
		final War3ObjectDataChangeset changeset = new War3ObjectDataChangeset();
		assertNotNull(changeset.getOriginal());
		assertNotNull(changeset.getCustom());
		assertEquals(0, changeset.getOriginal().size());
		assertEquals(0, changeset.getCustom().size());
		assertEquals('u', changeset.getExpectedKind());
		assertEquals('u', changeset.kind);
		assertFalse(changeset.detected);
		assertEquals("unam", changeset.getNameField().asStringValue());
		assertFalse(changeset.extended());
	}

	@Test
	public void nextcharSkipsJassSensitiveRanges() {
		final War3ObjectDataChangeset changeset = new War3ObjectDataChangeset();
		assertEquals('"', changeset.nextchar('!'));
		assertEquals('(', changeset.nextchar('&'));
		assertEquals(':', changeset.nextchar('/'));
		assertEquals('[', changeset.nextchar('@'));
		assertEquals(']', changeset.nextchar('['));
		assertEquals('{', changeset.nextchar('_'));
		assertEquals('!', changeset.nextchar('~'));
		assertEquals('a', changeset.nextchar('`'));
	}

	@Test
	public void unusedIdKeepsFirstCharacter() {
		final War3ObjectDataChangeset changeset = new War3ObjectDataChangeset();
		final War3ID unused = changeset.getunusedid(War3ID.fromString("hfoo"));
		assertEquals('h', unused.charAt(0));
		assertEquals('p', unused.charAt(3));
		assertEquals(unused, changeset.getunusedid(War3ID.fromString("hfoo")));
	}

	@Test
	public void expectedKindDrivesNameFieldAndExtended() {
		assertEquals("anam", new War3ObjectDataChangeset('a').getNameField().asStringValue());
		assertEquals("fnam", new War3ObjectDataChangeset('h').getNameField().asStringValue());
		assertEquals("unam", new War3ObjectDataChangeset('t').getNameField().asStringValue());
		assertEquals("gnam", new War3ObjectDataChangeset('q').getNameField().asStringValue());
		assertTrue(new War3ObjectDataChangeset('a').extended());
		assertFalse(new War3ObjectDataChangeset('h').extended());
	}

	@Test
	public void resetClearsStateAndExpectedKind() {
		final War3ObjectDataChangeset changeset = new War3ObjectDataChangeset();
		changeset.getCustom().put(War3ID.fromString("hfoo"),
				new ObjectDataChangeEntry(War3ID.fromString("hfoo"), War3ID.fromString("hfo1")));
		changeset.reset('a');
		assertEquals(0, changeset.getCustom().size());
		assertEquals(0, changeset.getOriginal().size());
		assertEquals('a', changeset.getExpectedKind());
		assertFalse(changeset.detected);
	}

	@Test
	public void emptyChangesetRoundTripsThroughMemoryStreams() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		assertTrue(new War3ObjectDataChangeset().save(out, false));
		out.flush();

		final War3ObjectDataChangeset loaded = new War3ObjectDataChangeset();
		assertTrue(loaded.load(input(bytes), WTS.DO_NOTHING, false));
		assertEquals(0, loaded.getOriginal().size());
		assertEquals(0, loaded.getCustom().size());
	}

	@Test
	public void integerFieldRoundTripsThroughMemoryStreams() throws Exception {
		final War3ObjectDataChangeset original = new War3ObjectDataChangeset();
		final War3ID unitId = War3ID.fromString("hfoo");
		final War3ID fieldId = War3ID.fromString("unam");
		final ObjectDataChangeEntry entry = new ObjectDataChangeEntry(unitId, new War3ID(0));
		final Change change = new Change();
		change.setId(fieldId);
		change.setVartype(War3ObjectDataChangeset.VAR_TYPE_INT);
		change.setLongval(7);
		entry.getChanges().add(fieldId, change);
		original.getOriginal().put(unitId, entry);

		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		assertTrue(original.save(out, false));
		out.flush();

		final War3ObjectDataChangeset loaded = new War3ObjectDataChangeset();
		assertTrue(loaded.load(input(bytes), WTS.DO_NOTHING, false));
		assertEquals(1, loaded.getOriginal().size());
		final ObjectDataChangeEntry loadedEntry = loaded.getOriginal().get(unitId);
		assertNotNull(loadedEntry);
		assertEquals(7, loadedEntry.getChanges().get(fieldId).get(0).getLongval());
		assertEquals(fieldId, loadedEntry.getChanges().get(fieldId).get(0).getId());
	}
}
