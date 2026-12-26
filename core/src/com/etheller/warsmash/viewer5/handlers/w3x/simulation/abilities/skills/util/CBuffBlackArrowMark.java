package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitClassification;

/** 职责：黑暗之球在目标身上的限时标记，死亡时按 UnitID1 / DataB / DataC 在尸体位置召唤黑暗之奴。
 * 召唤单位归属放箭者，并用限时生命 buff 控制持续时间；数值全部由能力装配时传入。 */
public class CBuffBlackArrowMark extends CBuffTimed {
	private final War3ID summonUnitId;
	private final int summonCount;
	private final float summonDuration;
	private final int ownerPlayerIndex;
	private final War3ID summonedBuffId;

	public CBuffBlackArrowMark(final int handleId, final War3ID alias, final float duration,
			final War3ID summonUnitId, final int summonCount, final float summonDuration,
			final int ownerPlayerIndex, final War3ID summonedBuffId) {
		super(handleId, alias, alias, duration);
		this.summonUnitId = summonUnitId;
		this.summonCount = summonCount;
		this.summonDuration = summonDuration;
		this.ownerPlayerIndex = ownerPlayerIndex;
		this.summonedBuffId = summonedBuffId;
	}

	@Override
	protected void onBuffAdd(final CSimulation game, final CUnit unit) {
	}

	@Override
	protected void onBuffRemove(final CSimulation game, final CUnit unit) {
	}

	/** 标记不是限时生命条，不占用单位的生命条显示。 */
	@Override
	public boolean isTimedLifeBar() {
		return false;
	}

	/** 单位死亡时先召唤再移除标记；标记的存在期即死亡召唤的生效期。 */
	@Override
	public void onDeath(final CSimulation game, final CUnit cUnit) {
		summonFrom(game, cUnit);
		super.onDeath(game, cUnit);
	}

	/** 按标记参数召唤；命中即死的那一箭也直接走这条路径，避免先挂 buff 再在同一击里触发死亡。 */
	public void summonFrom(final CSimulation simulation, final CUnit victim) {
		final int count = Math.max(1, this.summonCount);
		for (int i = 0; i < count; i++) {
			final CUnit summonedUnit = simulation.createUnitSimple(this.summonUnitId, this.ownerPlayerIndex,
					victim.getX(), victim.getY(), victim.getFacing());
			summonedUnit.addClassification(CUnitClassification.SUMMONED);
			summonedUnit.add(simulation, new CBuffTimedLife(simulation.getHandleIdAllocator().createId(),
					this.summonedBuffId, this.summonDuration, false));
		}
	}

	public War3ID getSummonUnitId() {
		return this.summonUnitId;
	}

	public int getSummonCount() {
		return this.summonCount;
	}

	public float getSummonDuration() {
		return this.summonDuration;
	}

	public int getOwnerPlayerIndex() {
		return this.ownerPlayerIndex;
	}

	public War3ID getSummonedBuffId() {
		return this.summonedBuffId;
	}
}
