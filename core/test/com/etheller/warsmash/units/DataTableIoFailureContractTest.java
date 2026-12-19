package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.File;
import java.io.IOException;

import com.etheller.warsmash.util.StringBundle;

import org.junit.jupiter.api.Test;

/** 职责：用会抛 IO 异常的具名输入流与不存在的文件验证数据表入口的失败包装。 */
public class DataTableIoFailureContractTest {

	@Test
	public void streamEntryPointsWrapIoFailures() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		try {
			table.readTXT(new FailingInputStream());
			fail("Expected a failing stream to be wrapped");
		}
		catch (final RuntimeException exception) {
			assertTrue(exception.getCause() instanceof IOException, exception.toString());
		}
	}

	@Test
	public void fileEntryPointsWrapMissingFiles() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final File missing = new File("non-existent-table-file");
		try {
			table.readTXT(missing);
			fail("Expected a missing file to be wrapped");
		}
		catch (final RuntimeException exception) {
			assertTrue(exception.getCause() instanceof IOException, exception.toString());
		}
		try {
			table.readTXT(missing, true);
			fail("Expected a missing file to be wrapped");
		}
		catch (final RuntimeException exception) {
			assertTrue(exception.getCause() instanceof IOException, exception.toString());
		}
		try {
			table.readSLK(missing);
			fail("Expected a missing file to be wrapped");
		}
		catch (final RuntimeException exception) {
			assertTrue(exception.getCause() instanceof IOException, exception.toString());
		}
	}

	@Test
	public void inheritFromDelegatesToCloneUnit() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element parent = new Element("hfoo", table);
		parent.setField("Name", "Footman");
		table.put("hfoo", parent);
		table.inheritFrom("hbar", "hfoo");
		assertEquals("Footman", table.get("hbar").getField("Name"));
	}
}
