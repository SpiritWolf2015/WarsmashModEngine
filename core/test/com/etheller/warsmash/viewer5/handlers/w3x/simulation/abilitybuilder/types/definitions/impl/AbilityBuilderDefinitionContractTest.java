package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.types.definitions.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.etheller.warsmash.units.DataTable;
import com.etheller.warsmash.units.Element;
import com.etheller.warsmash.util.StringBundle;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderConfiguration;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderDupe;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser.AbilityBuilderParser;

import org.junit.jupiter.api.Test;

/** 职责：用内存 GameObject 验证 abilitybuilder 定义类的能力类型创建与等级数据装配。 */
public class AbilityBuilderDefinitionContractTest {

	private static final War3ID A000 = War3ID.fromString("A000");

	private static CAbilityTypeDefinitionAbilityBuilder definition() {
		final AbilityBuilderConfiguration config = new AbilityBuilderConfiguration(new AbilityBuilderParser(),
				new AbilityBuilderDupe());
		assertNotNull(config.createDefinition());
		return config.createDefinition();
	}

	@Test
	public void nullEditorDataCreatesAliasOnlyType() {
		final CAbilityType<?> type = definition().createAbilityType(A000, null);
		assertNotNull(type);
		assertEquals(A000, type.getAlias());
		assertEquals(A000, type.getCode());
	}

	@Test
	public void inMemoryEditorDataBuildsLevelData() {
		final DataTable table = new DataTable(StringBundle.EMPTY);
		final Element data = new Element("A000", table);
		data.setField("levels", "1");
		data.setField("code", "A000");
		data.setField("Targs1", "air,ground");
		data.setField("Area1", "200");
		data.setField("Rng1", "600");
		data.setField("Cool1", "8");
		data.setField("DataA1", "100");
		final CAbilityType<?> type = definition().createAbilityType(A000, data);
		assertNotNull(type);
		assertEquals(1, type.getLevelCount());
		assertEquals(2, type.getTargetsAllowed(0).size());
	}
}
