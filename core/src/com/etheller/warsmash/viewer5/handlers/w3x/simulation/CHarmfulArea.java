package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

/** 职责：持续伤害区域的一条登记记录，保存来源单位、中心、半径与生效/终止 tick，供技能注册和查询使用。 */
public class CHarmfulArea {
	private final CUnit source;
	private final float x;
	private final float y;
	private final float radius;
	private int hurtTick;
	private final int firstHurtTick;
	private final int endTick;
	private final boolean hurtOnly;
	private final boolean stay;

	public CHarmfulArea(final CUnit source, final float x, final float y, final float radius, final int hurtTick,
			final int endTick, final boolean hurtOnly, final boolean stay) {
		this.source = source;
		this.x = x;
		this.y = y;
		this.radius = radius;
		this.hurtTick = hurtTick;
		this.firstHurtTick = hurtTick - 1;
		this.endTick = endTick;
		this.hurtOnly = hurtOnly;
		this.stay = stay;
	}

	public CUnit getSource() {
		return this.source;
	}

	public float getX() {
		return this.x;
	}

	public float getY() {
		return this.y;
	}

	public float getRadius() {
		return this.radius;
	}

	public int getHurtTick() {
		return this.hurtTick;
	}

	public void setHurtTick(final int hurtTick) {
		this.hurtTick = hurtTick;
	}

	public int getFirstHurtTick() {
		return this.firstHurtTick;
	}

	public int getEndTick() {
		return this.endTick;
	}

	public boolean isHurtOnly() {
		return this.hurtOnly;
	}

	public boolean isStay() {
		return this.stay;
	}
}
