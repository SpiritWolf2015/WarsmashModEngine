package com.etheller.warsmash.parsers.w3x.doo;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3i;
import com.etheller.warsmash.util.ParseUtils;
import com.etheller.warsmash.util.War3ID;
import com.google.common.io.LittleEndianDataInputStream;
import com.google.common.io.LittleEndianDataOutputStream;

import org.junit.jupiter.api.Test;

/** 职责：用内存小端流验证 DOO 值对象的字段往返、写出字节数与版本分支。 */
public class DooValueObjectContractTest {

	private static LittleEndianDataInputStream input(final ByteArrayOutputStream bytes) {
		return new LittleEndianDataInputStream(new ByteArrayInputStream(bytes.toByteArray()));
	}

	private static LittleEndianDataOutputStream output(final ByteArrayOutputStream bytes) {
		return new LittleEndianDataOutputStream(bytes);
	}

	private static RandomItemSet twoItemSet() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = output(bytes);
		out.writeInt(2);
		ParseUtils.writeWar3ID(out, War3ID.fromString("ratc"));
		out.writeInt(30);
		ParseUtils.writeWar3ID(out, War3ID.fromString("pghe"));
		out.writeInt(70);
		out.flush();
		final RandomItemSet set = new RandomItemSet();
		set.load(input(bytes));
		return set;
	}

	@Test
	public void terrainDoodadRoundTripsFixedFields() throws Exception {
		final TerrainDoodad source = new TerrainDoodad();
		source.setId(War3ID.fromString("Dtre"));
		source.setU1(7);
		source.getLocation()[0] = 8;
		source.getLocation()[1] = 9;
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = output(bytes);
		source.save(out, 8);
		out.flush();
		assertEquals(16, bytes.size());

		final TerrainDoodad loaded = new TerrainDoodad();
		loaded.load(input(bytes), 8);
		assertEquals(War3ID.fromString("Dtre"), loaded.getId());
		assertEquals(7, loaded.getU1());
		assertEquals(8, loaded.getLocation()[0]);
		assertEquals(9, loaded.getLocation()[1]);
	}

	@Test
	public void randomItemSetRoundTripsItemBytes() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = output(bytes);
		out.writeInt(2);
		ParseUtils.writeWar3ID(out, War3ID.fromString("ratc"));
		out.writeInt(30);
		ParseUtils.writeWar3ID(out, War3ID.fromString("pghe"));
		out.writeInt(70);
		out.flush();
		assertEquals(20, bytes.size());

		final RandomItemSet set = new RandomItemSet();
		set.load(input(bytes));
		assertEquals(20, set.getByteLength());
		final ByteArrayOutputStream saved = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream savedOut = output(saved);
		set.save(savedOut);
		savedOut.flush();
		assertArrayEquals(bytes.toByteArray(), saved.toByteArray());

		final ByteArrayOutputStream emptyBytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream emptyOut = output(emptyBytes);
		emptyOut.writeInt(0);
		emptyOut.flush();
		final RandomItemSet empty = new RandomItemSet();
		empty.load(input(emptyBytes));
		assertEquals(4, empty.getByteLength());
	}

	@Test
	public void doodadRoundTripsBothVersionBranches() throws Exception {
		final War3MapW3i information = new War3MapW3i(null);
		final Doodad source = new Doodad();
		source.setId(War3ID.fromString("Dtre"));
		source.setVariation(2);
		source.setAngle(1.5f);
		source.setFlags((short) 3);
		source.setLife((short) 90);
		source.setItemTable(5);
		source.setEditorId(6);
		source.getLocation()[0] = 10f;
		source.getScale()[1] = 2f;
		assertEquals(42, source.getByteLength(7));
		assertEquals(50, source.getByteLength(8));
		assertEquals(8, source.getU1().length);
		assertTrue(source.getItemSets().isEmpty());

		for (final int version : new int[] { 7, 8 }) {
			final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
			final LittleEndianDataOutputStream out = output(bytes);
			source.save(out, version, information);
			out.flush();
			assertEquals(source.getByteLength(version), bytes.size());

			final Doodad loaded = new Doodad();
			loaded.load(input(bytes), version, information);
			assertDoodadFields(source, loaded);
			if (version == 7) {
				assertEquals(-1, loaded.getItemTable());
			} else {
				assertEquals(5, loaded.getItemTable());
			}
		}
	}

	@Test
	public void doodadCountsItemSetsInByteLength() throws Exception {
		final War3MapW3i information = new War3MapW3i(null);
		final Doodad source = new Doodad();
		source.setId(War3ID.fromString("Dtre"));
		final RandomItemSet set = twoItemSet();
		source.getItemSets().add(set);
		assertEquals(50 + set.getByteLength(), source.getByteLength(8));
		assertEquals(42, source.getByteLength(7));

		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = output(bytes);
		source.save(out, 8, information);
		out.flush();
		assertEquals(source.getByteLength(8), bytes.size());
		final Doodad loaded = new Doodad();
		loaded.load(input(bytes), 8, information);
		assertEquals(War3ID.fromString("Dtre"), loaded.getId());
		assertEquals(1, loaded.getItemSets().size());
		assertEquals(20, loaded.getItemSets().get(0).getByteLength());
		assertNotNull(loaded.getLocation());
	}

	private void assertDoodadFields(final Doodad expected, final Doodad actual) {
		assertEquals(expected.getId(), actual.getId());
		assertEquals(expected.getVariation(), actual.getVariation());
		assertEquals(expected.getAngle(), actual.getAngle(), 0f);
		assertEquals(expected.getFlags(), actual.getFlags());
		assertEquals(expected.getLife(), actual.getLife());
		assertEquals(expected.getEditorId(), actual.getEditorId());
		assertEquals(10f, actual.getLocation()[0], 0f);
		assertEquals(2f, actual.getScale()[1], 0f);
	}
}
