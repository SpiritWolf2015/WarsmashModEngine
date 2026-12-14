package com.etheller.warsmash.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证 INI 解析的空流初值、大小写归一、注释跳过与序列化往返。 */
public class IniFileTest {

	@Test
	public void nullStreamKeepsEmptyCollections() {
		final IniFile ini = new IniFile(null);
		assertNotNull(ini.properties);
		assertNotNull(ini.sections);
		assertTrue(ini.properties.isEmpty());
		assertTrue(ini.sections.isEmpty());
		assertNull(ini.getSection("missing"));
	}

	@Test
	public void commentsAndCaseFoldingFollowIniConventions() {
		final IniFile ini = new IniFile("// 注释\n; 另一种注释\n\nRoot=one\n[Mixed]\nKey=Value\n[mixed]\nOther=Two\n");
		assertEquals("one", ini.properties.get("root"));
		assertNotNull(ini.getSection("MIXED"));
		assertEquals("Value", ini.getSection("mixed").get("key"));
		assertEquals("Two", ini.getSection("MiXeD").get("other"));
		assertEquals(1, ini.sections.size());
	}

	@Test
	public void saveAndLoadRoundTrip() {
		final IniFile ini = new IniFile("a=1\n[sec]\nb=2\n");
		assertEquals("a=1\r\n[sec]\r\nb=2", ini.save());

		// save 用 CRLF 分隔，load 按 LF 切分，往返前需归一换行
		final IniFile reloaded = new IniFile(ini.save().replace("\r\n", "\n"));
		assertEquals("1", reloaded.properties.get("a"));
		assertEquals("2", reloaded.getSection("sec").get("b"));
	}
}
