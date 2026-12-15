package com.etheller.warsmash.util;
// 职责：四字符 rawcode 与整数互转的边界与等价类测试。

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class RawcodeUtilsTest {

	@Test
	public void fourCharactersRoundTrip() {
		assertEquals(0x41304257, RawcodeUtils.toInt("A0BW"));
		assertEquals("A0BW", RawcodeUtils.toString(0x41304257));
	}

	@Test
	public void shortStringPadsLowOrderBytesWithZero() {
		assertEquals(0x41424300, RawcodeUtils.toInt("ABC"));
		assertEquals(0x41000000, RawcodeUtils.toInt("A"));
		assertEquals(0, RawcodeUtils.toInt(""));
		assertEquals("ABC\0", RawcodeUtils.toString(0x41424300));
	}

	@Test
	public void longerStringOnlyConsumesFirstFourBytes() {
		assertEquals(0x41304257, RawcodeUtils.toInt("A0BWXYZ"));
	}

	@Test
	public void trailingNulIsPreservedAsFourthCharacter() {
		assertEquals("Crs\0", RawcodeUtils.toString(RawcodeUtils.toInt("Crs\0")));
		assertEquals('\0', RawcodeUtils.toString(0x43727300).charAt(3));
	}

	@Test
	public void existingStringBufferIsAppendedNotCleared() {
		final StringBuffer buffer = new StringBuffer("pre:");
		assertEquals("pre:A0BW", RawcodeUtils.toString(0x41304257, buffer));
		assertEquals("pre:A0BW", buffer.toString());
	}

	@Test
	public void highBytesAreRenderedAsCharacters() {
		final String value = RawcodeUtils.toString(-1);
		assertEquals(4, value.length());
		assertEquals('\u00FF', value.charAt(0));
		assertEquals('\u00FF', value.charAt(3));
	}
}
