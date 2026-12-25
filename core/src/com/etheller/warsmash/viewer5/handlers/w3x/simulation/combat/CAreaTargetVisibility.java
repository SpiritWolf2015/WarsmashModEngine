package com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat;

/** 职责：范围效果对施法者不可见单位的可见性口径，按效果种类而非目标阵营决定，供移植技能共享。 */
public enum CAreaTargetVisibility {
	/** 迷雾与隐身单位均生效，如光环、雷霆一击、暴风雪一类的范围效果。 */
	ANY,
	/** 迷雾与普通隐身生效，但不对施法者看不见的幽灵类单位生效。 */
	NOT_HIDDEN_GHOST,
	/** 迷雾内单位生效，但不对未侦测到的隐身单位生效。 */
	NOT_INVISIBLE,
	/** 仅对施法者可见的单位生效，与指向性命令的口径一致。 */
	VISIBLE;
}
