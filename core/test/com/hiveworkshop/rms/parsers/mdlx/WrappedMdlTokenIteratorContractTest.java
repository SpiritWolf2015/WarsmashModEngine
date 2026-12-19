package com.hiveworkshop.rms.parsers.mdlx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;

import com.hiveworkshop.rms.parsers.mdlx.mdl.MdlTokenInputStream;

import org.junit.jupiter.api.Test;

/** 职责：用内存 MDL 文本块验证泛型对象 token 迭代器的属性写入与未知 token 返回。 */
public class WrappedMdlTokenIteratorContractTest {

	private static MdlTokenInputStream stream(final String text) {
		return new MdlTokenInputStream(ByteBuffer.wrap(text.getBytes(StandardCharsets.US_ASCII)));
	}

	@Test
	public void objectIdAndParentTokensUpdateTheGenericObject() {
		final FixedMdlxGenericObject object = new FixedMdlxGenericObject(0);
		final Iterator<String> iterator = object.readGeneric(stream("Bone {\n ObjectId 7,\n Parent 3,\n}\n"))
				.iterator();
		assertEquals("Bone", object.getName());
		assertFalse(iterator.hasNext());
		assertEquals(7, object.getObjectId());
		assertEquals(3, object.getParentId());
	}

	@Test
	public void unknownTokenIsReturnedByTheIterator() {
		final FixedMdlxGenericObject object = new FixedMdlxGenericObject(0);
		final Iterator<String> iterator = object.readGeneric(stream("Helper {\n UnknownToken,\n}\n")).iterator();
		assertTrue(iterator.hasNext());
		assertEquals("UnknownToken", iterator.next());
		assertFalse(iterator.hasNext());
	}

	@Test
	public void flagTokensAccumulateDeclaredBits() {
		final FixedMdlxGenericObject object = new FixedMdlxGenericObject(0);
		final Iterator<String> iterator = object
				.readGeneric(stream("Light {\n Billboarded,\n BillboardedLockX,\n CameraAnchored,\n}\n")).iterator();
		assertFalse(iterator.hasNext());
		assertEquals(0x8 | 0x10 | 0x80, object.getFlags());
	}

	@Test
	public void nextWithoutHasNextPropagatesLoadedToken() {
		final FixedMdlxGenericObject object = new FixedMdlxGenericObject(0);
		final Iterator<String> iterator = object.readGeneric(stream("Bone {\n UnknownToken,\n}\n")).iterator();
		assertEquals("UnknownToken", iterator.next());
	}
}
