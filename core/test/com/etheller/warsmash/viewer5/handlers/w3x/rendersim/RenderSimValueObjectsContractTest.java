package com.etheller.warsmash.viewer5.handlers.w3x.rendersim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.etheller.warsmash.datasources.MemoryDataSource;
import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;

import org.junit.jupiter.api.Test;

/** 职责：验证渲染部件类型数据的缓存分派与阴影类型值对象的字段往返。 */
public class RenderSimValueObjectsContractTest {

	private static DataTable table(final String id) {
		final DataTable data = new DataTable(StringBundle.EMPTY);
		data.put(id, new Element(id, data));
		return data;
	}

	@Test
	public void typeDataIsCreatedOnceAndThenCached() {
		final MemoryDataSource dataSource = new MemoryDataSource();
		final FixedRenderWidgetTypeData data = new FixedRenderWidgetTypeData(table("hfoo"), dataSource);
		final War3ID key = War3ID.fromString("hfoo");
		assertEquals("hfoo:hfoo", data.get(key));
		assertEquals(1, data.created);
		assertEquals("hfoo:hfoo", data.get(key));
		assertEquals(1, data.created);
		assertNull(data.get(War3ID.fromString("hbar")));
		assertEquals(1, data.created);
	}

	@Test
	public void emptyObjectDataNeverCreatesTypeData() {
		final FixedRenderWidgetTypeData data = new FixedRenderWidgetTypeData(new DataTable(StringBundle.EMPTY),
				new MemoryDataSource());
		assertNull(data.get(War3ID.fromString("hfoo")));
		assertEquals(0, data.created);
		assertEquals("ReplaceableTextures\\Shadows\\Shadow.blp", data.shadowTexture("Shadow"));
	}

	@Test
	public void shadowTypeExposesEveryDeclaredField() {
		final RenderShadowType shadow = new RenderShadowType("texture.blp", 1f, 2f, 3f, 4f);
		assertEquals("texture.blp", shadow.getTexture());
		assertEquals(1f, shadow.getX(), 0.0001f);
		assertEquals(2f, shadow.getY(), 0.0001f);
		assertEquals(3f, shadow.getWidth(), 0.0001f);
		assertEquals(4f, shadow.getHeight(), 0.0001f);
	}
}
