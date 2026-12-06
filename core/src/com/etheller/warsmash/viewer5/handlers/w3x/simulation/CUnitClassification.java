package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

import java.util.HashMap;
import java.util.Map;

/** 我们认为在 WC3 原始源码里这些大概叫 "Unit Types"，但社区习惯用语 "Unit Type" 指的是 WC3 源码所称的 "Unit Class"，因此这里改名为 "Unit Classification" 而非 "Unit Type" 或 "Unit Class" 以消除歧义。这与地图编辑器命名一致："Stats - Unit Classification"。
 */
public enum CUnitClassification {
	GIANT("giant", "GiantClass"),
	UNDEAD("undead", "UndeadClass"),
	SUMMONED("summoned"),
	MECHANICAL("mechanical", "MechanicalClass"),
	PEON("peon"),
	SAPPER("sapper"),
	TOWNHALL("townhall"),
	TREE("tree"),
	WARD("ward"),
	ANCIENT("ancient"),
	STANDON("standon"),
	NEUTRAL("neutral"),
	TAUREN("tauren", "TaurenClass");
	private static final Map<String, CUnitClassification> UNIT_EDITOR_KEY_TO_CLASSIFICATION = new HashMap<>();
	static {
		for (final CUnitClassification unitClassification : values()) {
			UNIT_EDITOR_KEY_TO_CLASSIFICATION.put(unitClassification.getUnitDataKey(), unitClassification);
		}
	}

	private String localeKey;
	private String unitDataKey;
	private String displayName;

	private CUnitClassification(final String unitDataKey, final String localeKey) {
		this.unitDataKey = unitDataKey;
		this.localeKey = localeKey;
	}

	private CUnitClassification(final String unitDataKey) {
		this.unitDataKey = unitDataKey;
		this.localeKey = null;
	}

	public String getUnitDataKey() {
		return this.unitDataKey;
	}

	public String getLocaleKey() {
		return this.localeKey;
	}

	public String getDisplayName() {
		return this.displayName;
	}

	public void setDisplayName(final String displayName) {
		this.displayName = displayName;
	}

	public static CUnitClassification parseUnitClassification(final String unitEditorKey) {
		return UNIT_EDITOR_KEY_TO_CLASSIFICATION.get(unitEditorKey.toLowerCase());
	}
}
