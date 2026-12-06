package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

/** 在游戏模拟逻辑需要时提供对地图数据的有限访问。不要在此添加查询任何不需要网络同步内容的方法。
 */
public interface CSimulationMapData {
	short getTerrainPathing(float x, float y);
}
