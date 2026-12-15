package com.etheller.warsmash.fdfparser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import com.etheller.warsmash.parsers.fdf.datamodel.FontDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FrameDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.datamodel.FrameTemplateEnvironment;
import com.etheller.warsmash.parsers.fdf.datamodel.MenuItem;
import com.etheller.warsmash.parsers.fdf.datamodel.TextJustify;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector2Definition;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector4Definition;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.FrameDefinitionField;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.visitor.GetMenuItemFieldVisitor;
import org.junit.jupiter.api.Test;

/** 职责：验证 FrameDefinitionFieldVisitor 对各类 frame_element 的字段构造与分派语义。 */
public class FrameDefinitionFieldVisitorTest {
	private static final String ALL_FIELDS = "Frame \"BACKDROP\" \"AllFields\" {\n"
			+ "Text \"hello\",\n"
			+ "Pair \"a\" \"b\",\n"
			+ "Width 0.5,\n"
			+ "DecorateFileNames,\n"
			+ "Size 1.0 2.0,\n"
			+ "Color3 1.0 2.0 3.0,\n"
			+ "Rect 1.0 2.0 3.0 4.0,\n"
			+ "RectComma 5.0, 6.0, 7.0, 8.0,\n"
			+ "SetPoint TOPLEFT, \"Parent\", BOTTOMLEFT, 0.1, 0.2,\n"
			+ "Anchor CENTER, 0.3, 0.4,\n"
			+ "Font \"Arial\", 12.0, \"bold\",\n"
			+ "SimpleFont \"Courier\", 10.0,\n"
			+ "Justify JUSTIFYCENTER,\n"
			+ "MenuItem \"Quit\", 0.0,\n"
			+ "MenuItem \"Save\", 1.0,\n"
			+ "String { Width 0.7, }\n"
			+ "}\n";

	/** 解析包含全部字段形态的内存片段。 */
	private FrameDefinition parseAll() {
		return FdfTestSupport.parse(ALL_FIELDS, new FrameTemplateEnvironment(), new InMemoryFDFParserBuilder());
	}

	@Test
	public void scalarAndStringFieldsKeepParsedValues() {
		final FrameDefinition frame = parseAll();
		assertEquals("hello", frame.getString("Text"));
		assertEquals("a", frame.getStringPair("Pair").getFirst());
		assertEquals("b", frame.getStringPair("Pair").getSecond());
		assertEquals(0.5f, frame.getFloat("Width"), 0f);
		assertTrue(frame.has("DecorateFileNames"));
		assertNotNull(frame.get("Text"));
	}

	@Test
	public void vectorVariantsKeepComponents() {
		final FrameDefinition frame = parseAll();
		final Vector2Definition size = frame.getVector2("Size");
		assertEquals(1.0f, size.getX(), 0f);
		assertEquals(2.0f, size.getY(), 0f);
		final Vector4Definition color3 = frame.getVector4("Color3");
		assertEquals(1.0f, color3.getX(), 0f);
		assertEquals(2.0f, color3.getY(), 0f);
		assertEquals(3.0f, color3.getZ(), 0f);
		assertEquals(1.0f, color3.getW(), 0f);
		final Vector4Definition rect = frame.getVector4("Rect");
		assertEquals(1.0f, rect.getX(), 0f);
		assertEquals(4.0f, rect.getW(), 0f);
		final Vector4Definition comma = frame.getVector4("RectComma");
		assertEquals(5.0f, comma.getX(), 0f);
		assertEquals(6.0f, comma.getY(), 0f);
		assertEquals(7.0f, comma.getZ(), 0f);
		assertEquals(8.0f, comma.getW(), 0f);
	}

	@Test
	public void setPointAndAnchorElementsAreCollected() {
		final FrameDefinition frame = parseAll();
		assertEquals(1, frame.getSetPoints().size());
		assertEquals(FramePoint.TOPLEFT, frame.getSetPoints().get(0).getMyPoint());
		assertEquals("Parent", frame.getSetPoints().get(0).getOther());
		assertEquals(FramePoint.BOTTOMLEFT, frame.getSetPoints().get(0).getOtherPoint());
		assertEquals(0.1f, frame.getSetPoints().get(0).getX(), 0f);
		assertEquals(0.2f, frame.getSetPoints().get(0).getY(), 0f);
		assertEquals(1, frame.getAnchors().size());
		assertEquals(FramePoint.CENTER, frame.getAnchors().get(0).getMyPoint());
		assertEquals(0.3f, frame.getAnchors().get(0).getX(), 0f);
		assertEquals(0.4f, frame.getAnchors().get(0).getY(), 0f);
	}

	@Test
	public void fontAndJustifyElementsKeepValues() {
		final FrameDefinition frame = parseAll();
		final FontDefinition font = frame.getFont("Font");
		assertEquals("Arial", font.getFontName());
		assertEquals(12.0f, font.getFontSize(), 0f);
		assertEquals("\"bold\"", font.getExtra());
		final FontDefinition simple = frame.getFont("SimpleFont");
		assertEquals("Courier", simple.getFontName());
		assertEquals(10.0f, simple.getFontSize(), 0f);
		assertNull(simple.getExtra());
		assertEquals(TextJustify.CENTER, frame.getTextJustify("Justify"));
	}

	@Test
	public void menuItemAndInnerFrameElementsAreCollected() {
		final FrameDefinition frame = parseAll();
		final List<FrameDefinitionField> items = frame.getFields("MenuItem");
		assertNotNull(items);
		assertEquals(2, items.size());
		final MenuItem first = items.get(0).visit(GetMenuItemFieldVisitor.INSTANCE);
		assertEquals("Quit", first.getText());
		assertEquals(0, first.getNumericValue());
		final MenuItem second = items.get(1).visit(GetMenuItemFieldVisitor.INSTANCE);
		assertEquals("Save", second.getText());
		assertEquals(1, second.getNumericValue());
		assertEquals(1, frame.getInnerFrames().size());
		assertEquals(0.7f, frame.getInnerFrames().get(0).getFloat("Width"), 0f);
	}

	@Test
	public void missingFieldsReturnNull() {
		final FrameTemplateEnvironment templates = new FrameTemplateEnvironment();
		final FrameDefinition frame = FdfTestSupport.parse("Frame \"BACKDROP\" \"Empty\" { }",
				templates, new InMemoryFDFParserBuilder());
		assertNotNull(frame);
		assertNull(frame.getString("Missing"));
		assertNull(frame.getStringPair("Missing"));
		assertNull(frame.getFloat("Missing"));
		assertNull(frame.getVector4("Missing"));
		assertNull(frame.getVector2("Missing"));
		assertNull(frame.getFont("Missing"));
		assertNull(frame.getTextJustify("Missing"));
		assertNull(frame.getFields("Missing"));
		assertTrue(frame.getInnerFrames().isEmpty());
		assertTrue(frame.getSetPoints().isEmpty());
		assertTrue(frame.getAnchors().isEmpty());
	}
}
