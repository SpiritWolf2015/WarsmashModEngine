package com.etheller.warsmash.parsers.w3x.doo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3i;
import com.etheller.warsmash.util.War3ID;
import com.google.common.io.LittleEndianDataInputStream;
import com.google.common.io.LittleEndianDataOutputStream;

import org.junit.jupiter.api.Test;

/** 职责：用内存小端流验证 DOO 文件的装饰物列表往返、字节长度公式与魔数失败分支。 */
public class War3MapDooRoundTripContractTest {

	private static LittleEndianDataInputStream input(final ByteArrayOutputStream bytes) {
		return new LittleEndianDataInputStream(new ByteArrayInputStream(bytes.toByteArray()));
	}

	private static War3MapDoo populated() throws Exception {
		final War3MapDoo doo = new War3MapDoo(null, new War3MapW3i(null));
		final Doodad doodad = new Doodad();
		doodad.setId(War3ID.fromString("D001"));
		doodad.setVariation(2);
		doodad.setAngle(1.5f);
		doodad.setFlags((short) 3);
		doodad.setLife((short) 90);
		doodad.setItemTable(7L);
		doodad.setEditorId(11);
		doodad.getLocation()[0] = 100f;
		doodad.getScale()[1] = 2f;
		doo.getDoodads().add(doodad);
		final TerrainDoodad terrain = new TerrainDoodad();
		terrain.setId(War3ID.fromString("D002"));
		terrain.setU1(42L);
		terrain.getLocation()[1] = 7L;
		doo.getTerrainDoodads().add(terrain);
		return doo;
	}

	@Test
	public void saveAndLoadKeepListsAndFields() throws Exception {
		final War3MapW3i information = new War3MapW3i(null);
		final War3MapDoo source = populated();
		assertEquals(82, source.getByteLength());
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		source.save(out, information);
		out.flush();
		assertEquals(source.getByteLength(), bytes.size());
		assertEquals('W', bytes.toByteArray()[0]);
		assertEquals('3', bytes.toByteArray()[1]);
		assertEquals('d', bytes.toByteArray()[2]);
		assertEquals('o', bytes.toByteArray()[3]);
		final War3MapDoo loaded = new War3MapDoo(input(bytes), information);
		assertEquals(0, loaded.getVersion());
		assertEquals(1, loaded.getDoodads().size());
		assertEquals(1, loaded.getTerrainDoodads().size());
		assertEquals(War3ID.fromString("D001"), loaded.getDoodads().get(0).getId());
		assertEquals(2, loaded.getDoodads().get(0).getVariation());
		assertEquals(11, loaded.getDoodads().get(0).getEditorId());
		assertEquals(100f, loaded.getDoodads().get(0).getLocation()[0], 0.0001f);
		assertEquals(War3ID.fromString("D002"), loaded.getTerrainDoodads().get(0).getId());
		assertEquals(42L, loaded.getTerrainDoodads().get(0).getU1());
		assertEquals(7L, loaded.getTerrainDoodads().get(0).getLocation()[1]);
	}

	@Test
	public void badMagicNumberLeavesListsEmpty() throws Exception {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
		out.write('X');
		out.write('X');
		out.write('X');
		out.write('X');
		out.flush();
		final War3MapDoo loaded = new War3MapDoo(input(bytes), new War3MapW3i(null));
		assertTrue(loaded.getDoodads().isEmpty());
		assertTrue(loaded.getTerrainDoodads().isEmpty());
		assertEquals(24, loaded.getByteLength());
	}
}
