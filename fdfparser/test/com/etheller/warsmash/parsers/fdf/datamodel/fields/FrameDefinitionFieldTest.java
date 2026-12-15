package com.etheller.warsmash.parsers.fdf.datamodel.fields;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.etheller.warsmash.parsers.fdf.datamodel.FontDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.MenuItem;
import com.etheller.warsmash.parsers.fdf.datamodel.TextJustify;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector2Definition;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector3Definition;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector4Definition;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.visitor.GetFloatFieldVisitor;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.visitor.GetFontFieldVisitor;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.visitor.GetMenuItemFieldVisitor;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.visitor.GetRepeatingFieldVisitor;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.visitor.GetStringFieldVisitor;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.visitor.GetStringPairFieldVisitor;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.visitor.GetTextJustifyFieldVisitor;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.visitor.GetVector2FieldVisitor;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.visitor.GetVector4FieldVisitor;

import org.junit.jupiter.api.Test;

/** 职责：验证 FDF 字段的构造取值、重复字段集合初值与 visitor 分派的等价类。 */
public class FrameDefinitionFieldTest {

	@Test
	public void scalarFieldsKeepConstructedValues() {
		assertEquals(2.5f, new FloatFrameDefinitionField(2.5f).getValue(), 0f);
		assertEquals("Footman", new StringFrameDefinitionField("Footman").getValue());
		final StringPairFrameDefinitionField pair = new StringPairFrameDefinitionField("a", "b");
		assertEquals("a", pair.getFirst());
		assertEquals("b", pair.getSecond());
		final FontDefinition font = new FontDefinition("Arial", 12f, "bold");
		assertSame(font, new FontFrameDefinitionField(font).getValue());
		assertEquals("Arial", font.getFontName());
		assertEquals(12f, font.getFontSize(), 0f);
		assertEquals("bold", font.getExtra());
		final MenuItem item = new MenuItem("Quit", 3);
		assertSame(item, new MenuItemFrameDefinitionField(item).getValue());
		assertEquals("Quit", item.getText());
		assertEquals(3, item.getNumericValue());
		assertEquals(TextJustify.CENTER, new TextJustifyFrameDefinitionField(TextJustify.CENTER).getValue());
	}

	@Test
	public void vectorFieldsKeepConstructedValues() {
		final Vector2Definition v2 = new Vector2Definition(1f, 2f);
		assertSame(v2, new Vector2FrameDefinitionField(v2).getValue());
		assertEquals(1f, v2.getX(), 0f);
		assertEquals(2f, v2.getY(), 0f);
		v2.setX(3f);
		v2.setY(4f);
		assertEquals(3f, v2.getX(), 0f);
		assertEquals(4f, v2.getY(), 0f);

		final Vector3Definition v3 = new Vector3Definition(1f, 2f, 3f);
		assertSame(v3, new Vector3FrameDefinitionField(v3).getValue());
		assertEquals(3f, v3.getZ(), 0f);

		final Vector4Definition v4 = new Vector4Definition(1f, 2f, 3f, 4f);
		assertSame(v4, new Vector4FrameDefinitionField(v4).getValue());
		v4.set(5f, 6f, 7f, 8f);
		assertEquals(5f, v4.getX(), 0f);
		assertEquals(8f, v4.getW(), 0f);
		v4.setX(9f);
		v4.setY(10f);
		v4.setZ(11f);
		v4.setW(12f);
		assertEquals(9f, v4.getX(), 0f);
		assertEquals(10f, v4.getY(), 0f);
		assertEquals(11f, v4.getZ(), 0f);
		assertEquals(12f, v4.getW(), 0f);
	}

	@Test
	public void repeatingFieldKeepsEmptyInitialAndInsertionOrder() {
		final RepeatingFrameDefinitionField repeating = new RepeatingFrameDefinitionField();
		assertEquals(0, repeating.size());
		assertNotNull(repeating.getFields());
		final FloatFrameDefinitionField first = new FloatFrameDefinitionField(1f);
		final StringFrameDefinitionField second = new StringFrameDefinitionField("two");
		repeating.add(first);
		repeating.add(second);
		assertEquals(2, repeating.size());
		assertSame(first, repeating.get(0));
		assertSame(second, repeating.get(1));
		assertSame(first, repeating.getFields().get(0));
	}

	@Test
	public void typedVisitorsReturnOnlyTheirMatchingValue() {
		assertEquals(2.5f, new FloatFrameDefinitionField(2.5f).visit(GetFloatFieldVisitor.INSTANCE), 0f);
		assertNull(new StringFrameDefinitionField("x").visit(GetFloatFieldVisitor.INSTANCE));
		assertEquals("Footman", new StringFrameDefinitionField("Footman").visit(GetStringFieldVisitor.INSTANCE));
		assertNull(new FloatFrameDefinitionField(1f).visit(GetStringFieldVisitor.INSTANCE));

		final StringPairFrameDefinitionField pair = new StringPairFrameDefinitionField("a", "b");
		assertSame(pair, pair.visit(GetStringPairFieldVisitor.INSTANCE));
		assertNull(new StringFrameDefinitionField("x").visit(GetStringPairFieldVisitor.INSTANCE));

		final FontDefinition font = new FontDefinition("Arial", 12f, "");
		assertSame(font, new FontFrameDefinitionField(font).visit(GetFontFieldVisitor.INSTANCE));
		assertNull(new FloatFrameDefinitionField(1f).visit(GetFontFieldVisitor.INSTANCE));
		final MenuItem item = new MenuItem("Quit", 3);
		assertSame(item, new MenuItemFrameDefinitionField(item).visit(GetMenuItemFieldVisitor.INSTANCE));
		assertEquals(TextJustify.LEFT,
				new TextJustifyFrameDefinitionField(TextJustify.LEFT).visit(GetTextJustifyFieldVisitor.INSTANCE));
		final Vector2Definition v2 = new Vector2Definition(1f, 2f);
		assertSame(v2, new Vector2FrameDefinitionField(v2).visit(GetVector2FieldVisitor.INSTANCE));
		assertNull(new Vector3FrameDefinitionField(new Vector3Definition(1f, 2f, 3f))
				.visit(GetVector2FieldVisitor.INSTANCE));
		final Vector4Definition v4 = new Vector4Definition(1f, 2f, 3f, 4f);
		assertSame(v4, new Vector4FrameDefinitionField(v4).visit(GetVector4FieldVisitor.INSTANCE));
	}

	@Test
	public void repeatingVisitorReturnsTheFieldList() {
		final RepeatingFrameDefinitionField repeating = new RepeatingFrameDefinitionField();
		assertSame(repeating.getFields(), repeating.visit(GetRepeatingFieldVisitor.INSTANCE));
		assertNull(new StringFrameDefinitionField("x").visit(GetRepeatingFieldVisitor.INSTANCE));
	}

	@Test
	public void everyFieldTypeDispatchesToAVisitor() {
		final FrameDefinitionField[] fields = new FrameDefinitionField[] {
				new RepeatingFrameDefinitionField(), new StringFrameDefinitionField("x"),
				new StringPairFrameDefinitionField("a", "b"), new FloatFrameDefinitionField(1f),
				new Vector3FrameDefinitionField(new Vector3Definition(1f, 2f, 3f)),
				new Vector4FrameDefinitionField(new Vector4Definition(1f, 2f, 3f, 4f)),
				new Vector2FrameDefinitionField(new Vector2Definition(1f, 2f)),
				new FontFrameDefinitionField(new FontDefinition("Arial", 12f, "")),
				new TextJustifyFrameDefinitionField(TextJustify.TOP),
				new MenuItemFrameDefinitionField(new MenuItem("Quit", 1)) };
		assertEquals(10, fields.length);
		for (int i = 0; i < fields.length; i++) {
			if (i == 1) {
				assertEquals("x", fields[i].visit(GetStringFieldVisitor.INSTANCE));
			} else {
				assertNull(fields[i].visit(GetStringFieldVisitor.INSTANCE));
			}
		}
		assertEquals("Quit", fields[9].visit(GetMenuItemFieldVisitor.INSTANCE).getText());
	}
}
