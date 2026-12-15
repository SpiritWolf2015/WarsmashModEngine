package com.etheller.warsmash.parsers.fdf.datamodel.fields.visitor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.parsers.fdf.datamodel.FontDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.MenuItem;
import com.etheller.warsmash.parsers.fdf.datamodel.TextJustify;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector2Definition;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector3Definition;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector4Definition;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.FloatFrameDefinitionField;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.FontFrameDefinitionField;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.FrameDefinitionField;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.FrameDefinitionFieldVisitor;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.MenuItemFrameDefinitionField;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.RepeatingFrameDefinitionField;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.StringFrameDefinitionField;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.StringPairFrameDefinitionField;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.TextJustifyFrameDefinitionField;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.Vector2FrameDefinitionField;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.Vector3FrameDefinitionField;
import com.etheller.warsmash.parsers.fdf.datamodel.fields.Vector4FrameDefinitionField;
import org.junit.jupiter.api.Test;

/** 职责：验证各 Get*FieldVisitor 只对自身字段类型返回值、对其余类型返回 null 的等价类。 */
public class GetFieldVisitorTest {
	private static final String STRING_VALUE = "text";
	private static final StringPairFrameDefinitionField STRING_PAIR = new StringPairFrameDefinitionField("a", "b");
	private static final Float FLOAT_VALUE = Float.valueOf(2.5f);
	private static final Vector3Definition VECTOR3 = new Vector3Definition(1f, 2f, 3f);
	private static final Vector4Definition VECTOR4 = new Vector4Definition(1f, 2f, 3f, 4f);
	private static final Vector2Definition VECTOR2 = new Vector2Definition(1f, 2f);
	private static final FontDefinition FONT = new FontDefinition("Arial", 12f, "bold");
	private static final TextJustify JUSTIFY = TextJustify.CENTER;
	private static final MenuItem MENU_ITEM = new MenuItem("Quit", 0);
	private static final RepeatingFrameDefinitionField REPEATING = new RepeatingFrameDefinitionField();

	/** 构造覆盖全部十种字段类型的一次遍历清单。 */
	private static List<FrameDefinitionField> buildFields() {
		final List<FrameDefinitionField> fields = new ArrayList<>();
		fields.add(REPEATING);
		fields.add(new StringFrameDefinitionField(STRING_VALUE));
		fields.add(STRING_PAIR);
		fields.add(new FloatFrameDefinitionField(FLOAT_VALUE.floatValue()));
		fields.add(new Vector3FrameDefinitionField(VECTOR3));
		fields.add(new Vector4FrameDefinitionField(VECTOR4));
		fields.add(new Vector2FrameDefinitionField(VECTOR2));
		fields.add(new FontFrameDefinitionField(FONT));
		fields.add(new TextJustifyFrameDefinitionField(JUSTIFY));
		fields.add(new MenuItemFrameDefinitionField(MENU_ITEM));
		return fields;
	}

	/** 断言 visitor 在全部字段类型上恰好命中一次且返回期望值。 */
	private <TYPE> void assertOnly(final FrameDefinitionFieldVisitor<TYPE> visitor, final TYPE expected) {
		int hits = 0;
		for (final FrameDefinitionField field : buildFields()) {
			final TYPE value = field.visit(visitor);
			if (value != null) {
				hits++;
				assertEquals(expected, value);
			}
		}
		assertEquals(1, hits);
	}

	@Test
	public void floatVisitorReturnsOnlyFloatValue() {
		assertOnly(GetFloatFieldVisitor.INSTANCE, FLOAT_VALUE);
	}

	@Test
	public void fontVisitorReturnsOnlyFontValue() {
		assertOnly(GetFontFieldVisitor.INSTANCE, FONT);
	}

	@Test
	public void menuItemVisitorReturnsOnlyMenuItemValue() {
		assertOnly(GetMenuItemFieldVisitor.INSTANCE, MENU_ITEM);
	}

	@Test
	public void repeatingVisitorReturnsOnlyRepeatingFields() {
		assertOnly(GetRepeatingFieldVisitor.INSTANCE, REPEATING.getFields());
	}

	@Test
	public void stringVisitorReturnsOnlyStringValue() {
		assertOnly(GetStringFieldVisitor.INSTANCE, STRING_VALUE);
	}

	@Test
	public void stringPairVisitorReturnsOnlyStringPairField() {
		assertOnly(GetStringPairFieldVisitor.INSTANCE, STRING_PAIR);
	}

	@Test
	public void textJustifyVisitorReturnsOnlyJustifyValue() {
		assertOnly(GetTextJustifyFieldVisitor.INSTANCE, JUSTIFY);
	}

	@Test
	public void vector2VisitorReturnsOnlyVector2Value() {
		assertOnly(GetVector2FieldVisitor.INSTANCE, VECTOR2);
	}

	@Test
	public void vector4VisitorReturnsOnlyVector4Value() {
		assertOnly(GetVector4FieldVisitor.INSTANCE, VECTOR4);
	}
}
