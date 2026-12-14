package com.etheller.warsmash.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

/** 职责：验证 SLK 解析的空流初值、魔数校验与单元格类型/稀疏行的边界行为。 */
public class SlkFileTest {

	@Test
	public void nullStreamKeepsEmptyRows() {
		final SlkFile slk = new SlkFile(null);
		assertNotNull(slk.rows);
		assertTrue(slk.rows.isEmpty());
	}

	@Test
	public void wrongMagicNumberIsRejected() {
		try {
			new SlkFile("NOTSLK\n");
			fail("Expected RuntimeException for wrong magic number");
		}
		catch (final RuntimeException expected) {
			assertEquals("WrongMagicNumber", expected.getMessage());
		}
	}

	@Test
	public void cellsDecodeStringsBooleansAndNumbers() {
		final String buffer = "ID;PWXL;N;E\n" + "B;X4;Y2\n" + "C;X1;Y1;K\"Name\"\n" + "C;X2;Y1;K\"unitID\"\n"
				+ "C;X1;Y2;K\"hfoo\"\n" + "C;X2;Y2;K42.5\n" + "C;X3;Y2;KTRUE\n" + "C;X4;Y2;KFALSE\n";
		final SlkFile slk = new SlkFile(buffer);
		assertEquals(2, slk.rows.size());
		assertEquals("Name", slk.rows.get(0).get(0));
		assertEquals("unitID", slk.rows.get(0).get(1));
		assertEquals("hfoo", slk.rows.get(1).get(0));
		assertEquals(42.5f, slk.rows.get(1).get(1));
		assertEquals(Boolean.TRUE, slk.rows.get(1).get(2));
		assertEquals(Boolean.FALSE, slk.rows.get(1).get(3));
	}

	@Test
	public void sparseRowsUseNullPlaceholders() {
		final SlkFile slk = new SlkFile("ID;\n" + "C;X3;Y2;K7\n");
		assertEquals(2, slk.rows.size());
		assertNull(slk.rows.get(0));
		assertNull(slk.rows.get(1).get(0));
		assertNull(slk.rows.get(1).get(1));
		assertEquals(7f, slk.rows.get(1).get(2));
	}
}
