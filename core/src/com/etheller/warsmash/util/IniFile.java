package com.etheller.warsmash.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IniFile {
	private static final Pattern NAME_PATTERN = Pattern.compile("^\\[(.+?)\\].*");
	private static final Pattern DATA_PATTERN = Pattern.compile("^(.+?)=(.*?)$");
	public final Map<String, String> properties = new HashMap<>();
	public final Map<String, Map<String, String>> sections = new HashMap<>();

	public IniFile(final String buffer) {
		if (buffer != null) {
			this.load(buffer);
		}
	}

	public void load(final String buffer) {
		// 在遇到某个段落之前添加的所有属性都归入属性表
		// map.
		// 一旦遇到段落，后续属性都归入该段落，直到
		// 匹配到另一个段落，依此类推。
		Map<String, String> section = this.properties;

		// 下面：用 \n 而不是 \r\n，因为并非直接从
		// 实际文件读取，而是来自 Java 转译后的内容
		for (final String line : buffer.split("\n")) {
			// INI defines comments as starting with a semicolon ';'.
			// 不过 Warcraft 3 的 INI 文件使用普通的 C 注释 '//'。
			// 另外，Warcraft 3 的文件中存在空行。
			// 因此，忽略符合上述任一条件的行。

			if ((line.length() != 0) && !line.startsWith("//") && !line.startsWith(";")) {
				final Matcher matcher = NAME_PATTERN.matcher(line);

				if (matcher.matches()) {
					final String name = matcher.group(1).trim().toLowerCase();

					section = this.sections.get(name);

					if (section == null) {
						section = new HashMap<>();

						this.sections.put(name, section);
					}
				}
				else {
					final Matcher dataMatcher = DATA_PATTERN.matcher(line);
					if (dataMatcher.matches()) {
						section.put(dataMatcher.group(1).toLowerCase(), dataMatcher.group(2));
					}
				}
			}

		}

	}

	public String save() {
		final List<String> lines = new ArrayList<>();

		for (final Map.Entry<String, String> entry : this.properties.entrySet()) {
			lines.add(entry.getKey() + "=" + entry.getValue());
		}

		for (final Map.Entry<String, Map<String, String>> sectionData : this.sections.entrySet()) {
			lines.add("[" + sectionData.getKey() + "]");

			for (final Map.Entry<String, String> entry : sectionData.getValue().entrySet()) {
				lines.add(entry.getKey() + "=" + entry.getValue());
			}
		}

		return String.join("\r\n", lines);
	}

	public Map<String, String> getSection(final String name) {
		return this.sections.get(name.toLowerCase());
	}
}
