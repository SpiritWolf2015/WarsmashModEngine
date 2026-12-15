package com.etheller.warsmash.parsers.fdf.datamodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;

import org.junit.jupiter.api.Test;

/** 职责：验证 FDF 数据模型的小值类型与标志位解析工具的边界与等价类。 */
public class FdfDataModelHelpersTest {

	@Test
	public void fontFlagsParsesPipeSeparatedValues() {
		final EnumSet<FontFlags> both = FontFlags.parseFontFlags("FIXEDSIZE|PASSWORDFIELD");
		assertEquals(2, both.size());
		assertTrue(both.contains(FontFlags.FIXEDSIZE));
		assertTrue(both.contains(FontFlags.PASSWORDFIELD));
		assertTrue(FontFlags.parseFontFlags("").isEmpty());
		assertEquals(1, FontFlags.parseFontFlags("FIXEDSIZE||").size());
	}

	@Test
	public void controlStyleHandlesNullAndEmptySegments() {
		assertTrue(ControlStyle.parseControlStyle(null).isEmpty());
		final EnumSet<ControlStyle> styles = ControlStyle.parseControlStyle("AUTOTRACK|HIGHLIGHTONFOCUS|");
		assertEquals(2, styles.size());
		assertTrue(styles.contains(ControlStyle.AUTOTRACK));
		assertTrue(styles.contains(ControlStyle.HIGHLIGHTONFOCUS));
	}

	@Test
	public void cornerFlagsParsesSelectedCorners() {
		final EnumSet<BackdropCornerFlags> corners = BackdropCornerFlags.parseCornerFlags("UL|BR|T");
		assertEquals(3, corners.size());
		assertTrue(corners.contains(BackdropCornerFlags.UL));
		assertTrue(corners.contains(BackdropCornerFlags.BR));
		assertTrue(corners.contains(BackdropCornerFlags.T));
		assertTrue(BackdropCornerFlags.parseCornerFlags("").isEmpty());
	}

	@Test
	public void vector3KeepsComponents() {
		final Vector3Definition vector = new Vector3Definition(1.5f, 2.5f, 3.5f);
		assertEquals(1.5f, vector.getX(), 0f);
		assertEquals(2.5f, vector.getY(), 0f);
		assertEquals(3.5f, vector.getZ(), 0f);
	}

	@Test
	public void anchorDefinitionRendersDiagnosticString() {
		final AnchorDefinition anchor = new AnchorDefinition(FramePoint.TOPLEFT, 0.1f, 0.2f);
		assertEquals(FramePoint.TOPLEFT, anchor.getMyPoint());
		assertEquals(0.1f, anchor.getX(), 0f);
		assertEquals(0.2f, anchor.getY(), 0f);
		assertTrue(anchor.toString().contains("AnchorDefinition"));
		assertTrue(anchor.toString().contains("TOPLEFT"));
	}

	@Test
	public void enumerationsExposeExpectedConstants() {
		assertEquals(16, FrameEvent.values().length);
		assertEquals(FrameEvent.MOUSE_ENTER, FrameEvent.valueOf("MOUSE_ENTER"));
		assertEquals(HighlightAlphaMode.ADD, HighlightAlphaMode.valueOf("ADD"));
		assertEquals(HighlightType.FILETEXTURE, HighlightType.valueOf("FILETEXTURE"));
	}

	@Test
	public void frameDefinitionRendersDiagnosticString() {
		final FrameDefinition frame = new FrameDefinition(FrameClass.Frame, "BACKDROP", "Named");
		assertEquals("Named", frame.getName());
		assertEquals("BACKDROP", frame.getFrameType());
		assertEquals(FrameClass.Frame, frame.getFrameClass());
		assertTrue(frame.toString().contains("FrameDefinition"));
		assertTrue(frame.toString().contains("Named"));
	}
}
