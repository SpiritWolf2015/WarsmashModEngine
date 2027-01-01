package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.behavior.callback.stringcallbacks;

import java.util.List;
import java.util.Map;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.core.ABLocalStoreKeys;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.template.DataFieldLetter;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.impl.CAbilityTypeAbilityBuilderLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuff;

/** 职责：按叠加类型字段的位标记选择非叠加属性 buff 的叠加键。 */
public class ABCallbackGetStackingKeyFromAbilityData extends ABStringCallback {

	private DataFieldLetter dataField;
	private String flag;
	private ABStringCallback nonStackingKey;

	@SuppressWarnings("unchecked")
	@Override
	public String callback(final CSimulation game, final CUnit caster, final Map<String, Object> localStore,
			final int castId) {
		final List<CAbilityTypeAbilityBuilderLevelData> levelData = (List<CAbilityTypeAbilityBuilderLevelData>) localStore
				.get(ABLocalStoreKeys.LEVELDATA);
		final int level = (int) localStore.get(ABLocalStoreKeys.CURRENTLEVEL);
		final String data = levelData.get(level - 1).getData().get(this.dataField.getIndex());
		final int flags = "-".equals(data) ? 0 : Integer.parseInt(data);
		if ((flags & bitFor(this.flag)) != 0) {
			return NonStackingStatBuff.ALLOW_STACKING_KEY;
		}
		return this.nonStackingKey.callback(game, caster, localStore, castId);
	}

	private static int bitFor(final String flag) {
		if ("DAMAGE".equals(flag)) {
			return 1;
		}
		if ("MOVEMENT".equals(flag)) {
			return 2;
		}
		if ("ATTACKRATE".equals(flag)) {
			return 4;
		}
		if ("KILLUNIT".equals(flag)) {
			return 8;
		}
		throw new IllegalArgumentException("unknown stacking flag: " + flag);
	}
}
