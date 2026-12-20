package com.etheller.warsmash.units.custom;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Hashtable;
import java.util.Map;

/**
 *
 * @author Deaod
 *
 */
public class WTSFile implements WTS {
	private final InputStream source;
	private final Map<Integer, String> trigStrings = new Hashtable<>();


	private void parse() throws IOException {
		final byte[] rawData = this.source.readAllBytes();
		Charset charset = StandardCharsets.UTF_8;
		int offset = 0;
		if (rawData.length >= 2) {
			final int first = rawData[0] & 0xFF;
			final int second = rawData[1] & 0xFF;
			if ((first == 0xFF) && (second == 0xFE)) {
				// 中文地图的 war3map.wts 常见 UTF-16LE 带 BOM
				charset = StandardCharsets.UTF_16LE;
				offset = 2;
			} else if ((first == 0xFE) && (second == 0xFF)) {
				charset = StandardCharsets.UTF_16BE;
				offset = 2;
			} else if ((rawData.length >= 3) && (first == 0xEF) && (second == 0xBB)
					&& ((rawData[2] & 0xFF) == 0xBF)) {
				// UTF-8 BOM 只需跳过字节，字符集仍是 UTF-8
				offset = 3;
			}
		}
		final BufferedReader sourceReader = new BufferedReader(new InputStreamReader(
				new ByteArrayInputStream(rawData, offset, rawData.length - offset), charset));
		ParseState state = ParseState.NEXT_TRIGSTR;

		String currentLine = sourceReader.readLine();
		int id = 0;
		final StringBuilder data = new StringBuilder();

		while (currentLine != null) {
						{
				final Object _sw22 = state;
					if ((((Enum<?>) _sw22).name().equals("NEXT_TRIGSTR"))) {

										if (currentLine.startsWith("STRING ")) {
											id = Integer.parseInt(currentLine.substring(7));
											state = ParseState.START_OF_DATA;
										}


					} else if ((((Enum<?>) _sw22).name().equals("START_OF_DATA"))) {

										if (currentLine.startsWith("{")) {
											state = ParseState.END_OF_DATA;
										}


					} else if ((((Enum<?>) _sw22).name().equals("END_OF_DATA"))) {

										if (currentLine.startsWith("}")) {
											this.trigStrings.put(id, data.toString());
											data.setLength(0);
											state = ParseState.NEXT_TRIGSTR;
										} else {
											if (!data.isEmpty()) {
												data.append('\n');
											}
											data.append(currentLine);
										}


					}
			}
			currentLine = sourceReader.readLine();
		}
		sourceReader.close();
	}

	public WTSFile(final InputStream inputStream) throws IOException {
		this.source = inputStream;
		parse();
	}

	public WTSFile(final Path source) throws IOException {
		this(Files.newInputStream(source));
	}

	public WTSFile(final String sourcePath) throws IOException {
		this(Paths.get(sourcePath));
	}

	@Override
	public String get(final int index) {
		return this.trigStrings.get(index);
	}

}
