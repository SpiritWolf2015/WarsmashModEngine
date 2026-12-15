package com.etheller.warsmash.util;
// 职责：War3ID 的构造、三字符特例、字符替换与值对象语义测试。

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class War3IDTest {

	@Test
	public void fromStringKeepsBigEndianCharacterOrder() {
		final War3ID id = War3ID.fromString("A0BW");
		assertEquals(0x41304257, id.getValue());
		assertEquals("A0BW", id.asStringValue());
		assertEquals("A0BW", id.toString());
		assertEquals('A', id.charAt(0));
		assertEquals('0', id.charAt(1));
		assertEquals('B', id.charAt(2));
		assertEquals('W', id.charAt(3));
		assertEquals(0, War3ID.NONE.getValue());
		assertEquals("\0\0\0\0", War3ID.NONE.asStringValue());
	}

	@Test
	public void threeCharacterIdIsPaddedWithNul() {
		final War3ID id = War3ID.fromString("Crs");
		assertEquals(0x43727300, id.getValue());
		assertEquals("Crs", id.asStringValue());
	}

	@Test
	public void trailingSpaceIsTrimmedLikeNul() {
		assertEquals("Abc", new War3ID(RawcodeUtils.toInt("Abc ")).asStringValue());
	}

	@Test
	public void invalidLengthIsRejectedWithDiagnostic() {
		String message = null;
		try {
			War3ID.fromString("ABCDE");
		}
		catch (final IllegalArgumentException exc) {
			message = exc.getMessage();
		}
		assertTrue(message != null);
		assertTrue(message.contains("got 5"));
	}

	@Test
	public void setReplacesOneCharacter() {
		final War3ID id = War3ID.fromString("A0BW");
		assertEquals("A0XW", id.set(2, 'X').asStringValue());
		assertEquals("X0BW", id.set(0, 'X').asStringValue());
		assertEquals("A0BW", id.asStringValue());
	}

	@Test
	public void equalityHashCodeAndOrderingUseTheIntValue() {
		final War3ID first = War3ID.fromString("AAAA");
		final War3ID same = new War3ID(first.getValue());
		final War3ID later = War3ID.fromString("AAAB");
		assertEquals(first, first);
		assertEquals(first, same);
		assertEquals(first.hashCode(), same.hashCode());
		assertNotEquals(first, later);
		assertFalse(first.equals(null));
		assertFalse(first.equals("AAAA"));
		assertTrue(first.compareTo(later) < 0);
		assertTrue(later.compareTo(first) > 0);
		assertEquals(0, first.compareTo(same));
		assertSame(first, first);
	}
}
