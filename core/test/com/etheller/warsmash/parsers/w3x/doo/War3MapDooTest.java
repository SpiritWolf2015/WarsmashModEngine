package com.etheller.warsmash.parsers.w3x.doo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3i;

import org.junit.jupiter.api.Test;

/** 职责：验证 DOO 预置物文件在空流下的列表与版本初值。 */
public class War3MapDooTest {

	@Test
	public void nullStreamKeepsEmptyDoodadLists() throws Exception {
		final War3MapDoo doo = new War3MapDoo(null, new War3MapW3i(null));
		assertNotNull(doo.getDoodads());
		assertTrue(doo.getDoodads().isEmpty());
		assertNotNull(doo.getTerrainDoodads());
		assertTrue(doo.getTerrainDoodads().isEmpty());
		assertEquals(0, doo.getVersion());
		assertNotNull(doo.getU1());
		assertNotNull(doo.getU2());
	}
}
