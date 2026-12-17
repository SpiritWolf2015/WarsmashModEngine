package com.etheller.warsmash.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.units.StringKey;

import org.junit.jupiter.api.Test;

/** 职责：用内存图像、固定向量与具名输入验证 util 剩余洼地的边界、常量装配与失败原因。 */
public class CoreUtilRemainingContractTest {

	@Test
	public void textureBufferKeepsRgbaComponentOrder() {
		final BufferedImage image = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
		image.setRGB(0, 0, 0x11223344);
		image.setRGB(1, 0, 0x55667788);
		final ByteBuffer buffer = (ByteBuffer) ImageUtils.getTextureBuffer(image);
		assertEquals(8, buffer.limit());
		assertEquals(ByteOrder.nativeOrder(), buffer.order());
		final byte[] expected = new byte[] { 0x22, 0x33, 0x44, 0x11, 0x66, 0x77, (byte) 0x88, 0x55 };
		for (int i = 0; i < expected.length; i++) {
			assertEquals(expected[i], buffer.get(i));
		}
		assertNotNull(ImageUtils.DEFAULT_ICON_PATH);
	}

	@Test
	public void forceBufferedImagesRgbReturnsSameImageForSrgb() {
		final BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
		assertSame(image, ImageUtils.forceBufferedImagesRGB(image));
	}

	@Test
	public void loadConstantsReadsFieldsAndBuildsRaceManager() {
		final int oldMaxPlayers = WarsmashConstants.MAX_PLAYERS;
		final int oldGameVersion = WarsmashConstants.GAME_VERSION;
		final String[] oldJassFileList = WarsmashConstants.JASS_FILE_LIST;
		final DataTable ini = new DataTable(StringBundle.EMPTY);
		final Element emulator = new Element("Emulator", ini);
		emulator.setField("MaxPlayers", "16");
		emulator.setField("GameVersion", "1");
		emulator.setField("CatchCursor", "1");
		emulator.setField("FullScreenMenuBackdrop", "1");
		final List<String> scripts = new ArrayList<>();
		scripts.add("Scripts\\common.j");
		scripts.add("Scripts\\war3map.j");
		emulator.setField("JassFileList", scripts);
		emulator.setField("EnableMusic", "1");
		emulator.setField("InputHotkeyMode", "2");
		emulator.setField("Races", "Human,Orc");
		final Element human = new Element("Human", ini);
		human.setField("RaceID", "1");
		human.setField("RacePrefID", "1");
		ini.put("Human", human);
		final Element orc = new Element("Orc", ini);
		orc.setField("RaceID", "2");
		orc.setField("RacePrefID", "2");
		ini.put("Orc", orc);
		try {
			WarsmashConstants.loadConstants(emulator, ini);
			assertEquals(16, WarsmashConstants.MAX_PLAYERS);
			assertEquals(1, WarsmashConstants.GAME_VERSION);
			assertEquals(2, WarsmashConstants.INPUT_HOTKEY_MODE);
			assertTrue(WarsmashConstants.ENABLE_MUSIC);
			assertArrayEquals(new String[] { "Scripts\\common.j", "Scripts\\war3map.j" },
					WarsmashConstants.JASS_FILE_LIST);
			assertNotNull(WarsmashConstants.RACE_MANAGER);
			assertEquals("W3XP", WarsmashConstants.getGameId());
		}
		finally {
			WarsmashConstants.MAX_PLAYERS = oldMaxPlayers;
			WarsmashConstants.GAME_VERSION = oldGameVersion;
			WarsmashConstants.JASS_FILE_LIST = oldJassFileList;
		}
	}

	@Test
	public void missingRaceDataReportsEnglishReason() {
		final int oldMaxPlayers = WarsmashConstants.MAX_PLAYERS;
		final DataTable ini = new DataTable(StringBundle.EMPTY);
		final Element emulator = new Element("Emulator", ini);
		emulator.setField("Races", "Unknown");
		try {
			WarsmashConstants.loadConstants(emulator, ini);
			fail("Expected IllegalStateException for missing race");
		}
		catch (final IllegalStateException expected) {
			assertEquals("Missing data in warsmash.ini for race: Unknown", expected.getMessage());
		}
		finally {
			WarsmashConstants.MAX_PLAYERS = oldMaxPlayers;
		}
	}

	@Test
	public void rayTriangleIntersectionAssertsHitMissAndDegenerateCases() {
		final Vector3 t1 = new Vector3(0f, 0f, 0f);
		final Vector3 t2 = new Vector3(1f, 0f, 0f);
		final Vector3 t3 = new Vector3(0f, 1f, 0f);
		final Vector3 intersection = new Vector3();
		final Ray hit = new Ray(new Vector3(0.2f, 0.2f, 1f), new Vector3(0f, 0f, -1f));
		assertTrue(FixedIntersector.intersectRayTriangle(hit, t1, t2, t3, intersection));
		assertEquals(0.2f, intersection.x, 0.0001f);
		assertEquals(0.2f, intersection.y, 0.0001f);
		assertEquals(0f, intersection.z, 0.0001f);
		final Ray miss = new Ray(new Vector3(2f, 2f, 1f), new Vector3(0f, 0f, -1f));
		assertTrue(!FixedIntersector.intersectRayTriangle(miss, t1, t2, t3, intersection));
		assertTrue(!FixedIntersector.intersectRayTriangle(hit, t1, t2, t2, null));
		final Ray coplanar = new Ray(new Vector3(0.2f, 0.2f, 0f), new Vector3(0f, 0f, -1f));
		assertTrue(FixedIntersector.intersectRayTriangle(coplanar, t1, t2, t3, intersection));
		assertEquals(0.2f, intersection.x, 0.0001f);
	}

	@Test
	public void stringKeyAndVector4KeepCaseInsensitiveAndBoundaryContracts() {
		final StringKey first = new StringKey("Hp");
		final StringKey second = new StringKey("hp");
		assertEquals(first, second);
		assertEquals(first.hashCode(), second.hashCode());
		assertTrue(!first.equals(new StringKey("Mana")));
		assertTrue(!first.equals(null));
		assertEquals("Hp", first.getString());
		final Vector4 vector = new Vector4(1f, 2f, 3f, 4f);
		vector.scl(2f);
		assertEquals(2f, vector.x, 0f);
		assertEquals(4f, vector.y, 0f);
		assertEquals(6f, vector.z, 0f);
		assertEquals(8f, vector.w, 0f);
	}
}
