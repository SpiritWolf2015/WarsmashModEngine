package com.etheller.warsmash.units.custom;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

public class WTSFileEncodingTest {
	@Test
	public void utf16LeBomIsDecoded() throws Exception {
		final String content = "STRING 7\n{\n中文地图描述\n}\n";
		final byte[] body = content.getBytes(StandardCharsets.UTF_16LE);
		final byte[] data = new byte[body.length + 2];
		data[0] = (byte) 0xFF;
		data[1] = (byte) 0xFE;
		System.arraycopy(body, 0, data, 2, body.length);
		final WTSFile wts = new WTSFile(new ByteArrayInputStream(data));
		assertEquals("中文地图描述", wts.get(7));
	}

	@Test
	public void utf8BomIsSkipped() throws Exception {
		final String content = "STRING 9\n{\n地图名称\n}\n";
		final byte[] body = content.getBytes(StandardCharsets.UTF_8);
		final byte[] data = new byte[body.length + 3];
		data[0] = (byte) 0xEF;
		data[1] = (byte) 0xBB;
		data[2] = (byte) 0xBF;
		System.arraycopy(body, 0, data, 3, body.length);
		final WTSFile wts = new WTSFile(new ByteArrayInputStream(data));
		assertEquals("地图名称", wts.get(9));
	}
}
