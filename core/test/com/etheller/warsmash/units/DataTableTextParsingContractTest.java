package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import com.etheller.warsmash.util.StringBundle;

import org.junit.jupiter.api.Test;

/** 职责：用内存文本流验证数据表的 TXT/SLK 解析、BOM、注释、引号与列表分派。 */
public class DataTableTextParsingContractTest {

	private static ByteArrayInputStream bytes(final String text) {
		return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
	}

	@Test
	public void nullStreamsAreIgnored() throws Exception {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		table.readTXT((InputStream) null, true);
		table.readSLK((InputStream) null);
		assertTrue(table.keySet().isEmpty());
	}

	@Test
	public void txtParsesSectionsCommentsQuotesAndLists() throws Exception {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final String text = "\ufeff[hfoo]\n" + "// whole line comment\n" + "Name=Footman\n"
				+ "List=a,b,\"c,d\",e// trailing comment\n" + "Quoted=\"a,b\"\n" + "Empty=\n";
		table.readTXT(bytes(text), true);
		assertTrue(table.keySet().contains("hfoo"));
		final Element unit = table.get("hfoo");
		assertNotNull(unit);
		assertEquals("Footman", unit.getField("Name"));
		assertEquals("a,b,c,d,e", unit.getField("List"));
		assertEquals("a,b", unit.getField("Quoted"));
		assertEquals("", unit.getField("Empty"));
	}

	@Test
	public void txtCanProduceFlagControlsElementRegistration() throws Exception {
		final DataTable produced = new DataTable(StringBundle.EMPTY);
		produced.readTXT(bytes("[hfoo]\nName=Footman\n"), true);
		assertEquals("Footman", produced.get("hfoo").getField("Name"));
		final DataTable silent = new DataTable(StringBundle.EMPTY);
		silent.readTXT(bytes("[hfoo]\nName=Footman\n"), false);
		assertTrue(silent.keySet().isEmpty());
	}

	@Test
	public void slkParsesFlippedBoundsQuotedAndPlainFields() throws Exception {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final String slk = "ID;PWXL;N;E\n" + "P;PGeneral\n" + "F;P0;DG0G8\n" + "B;Y3;X2;\n"
				+ "C;Y1;X1;K\"unitID\"\n" + "C;Y1;X2;K\"Name\"\n" + "C;Y2;X1;K\"hfoo\"\n"
				+ "C;Y2;X2;K\"Footman\"\n" + "E\n";
		table.readSLK(bytes(slk));
		assertEquals("Footman", table.get("hfoo").getField("Name"));
	}

	@Test
	public void slkFlippedLayoutNeedsRowMarkers() throws Exception {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final String slk = "ID;PWXL;N;E\n" + "B;X3;Y2;\n" + "O;PGeneral\n" + "C;X1;Y1;KunitID\n"
				+ "C;X2;Y1;KName\n" + "C;X1;Y2;Khfoo\n" + "C;X2;Y2;KFootman\n" + "E\n";
		try {
			table.readSLK(bytes(slk));
			fail("Expected a flipped layout without row markers to be rejected");
		}
		catch (final NullPointerException exception) {
			assertTrue(table.keySet().isEmpty());
		}
	}

	@Test
	public void slkAcceptsAnUnusualHeader() throws Exception {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		table.readSLK(bytes("HEADER\nB;Y2;X2;\nC;Y1;X1;K\"unitID\"\nE\n"));
		assertTrue(table.keySet().isEmpty());
	}
}
