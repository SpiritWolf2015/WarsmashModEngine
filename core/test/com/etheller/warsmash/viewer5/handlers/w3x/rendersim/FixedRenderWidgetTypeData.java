package com.etheller.warsmash.viewer5.handlers.w3x.rendersim;

import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.units.ObjectData;
import com.etheller.warsmash.util.War3ID;

/** 职责：为渲染部件类型数据装配提供记录创建次数的具名内存实现。 */
public class FixedRenderWidgetTypeData extends RenderWidgetTypeData<String> {

	public int created;

	public FixedRenderWidgetTypeData(final ObjectData objectData, final DataSource dataSource) {
		super(objectData, dataSource, null);
	}

	@Override
	protected String createTypeData(final War3ID key, final GameObject row) {
		this.created++;
		return row.getId() + ":" + key.asStringValue();
	}

	public String shadowTexture(final String name) {
		return this.getShadowTexture(name);
	}
}
