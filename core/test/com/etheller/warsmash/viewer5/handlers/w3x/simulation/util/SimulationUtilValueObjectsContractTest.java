package com.etheller.warsmash.viewer5.handlers.w3x.simulation.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.util.War3ID;
import org.junit.jupiter.api.Test;

/** 职责：验证模拟层工具包的哈希表、库存信息、布尔接收器与错误键枚举契约。 */
public class SimulationUtilValueObjectsContractTest {

	@Test
	public void hashtableCreatesChildTablesOverwritesAndRemovesOnNull() {
		final CHashtable table = new CHashtable();
		assertNull(table.load(1, 2));
		table.save(1, 2, "first");
		assertEquals("first", table.load(1, 2));
		table.save(1, 2, "second");
		assertEquals("second", table.load(1, 2));
		table.save(1, 3, 7);
		assertEquals(7, table.load(1, 3));
		assertNull(table.load(2, 2));
		table.save(1, 2, null);
		assertNull(table.load(1, 2));
		assertEquals(7, table.load(1, 3));
	}

	@Test
	public void stockInfoKeepsStockAndDelayFields() {
		final StockInfo info = new StockInfo();
		assertEquals(0, info.getStock());
		assertEquals(0, info.getDelayStartTime());
		assertEquals(0, info.getDelayEndTime());
		info.setStock(4);
		info.setDelay(10, 25);
		assertEquals(4, info.getStock());
		assertEquals(10, info.getDelayStartTime());
		assertEquals(25, info.getDelayEndTime());
	}

	@Test
	public void booleanActivationReceiverReportsOkAndAllFailureReasons() {
		final BooleanAbilityActivationReceiver receiver = new BooleanAbilityActivationReceiver();
		assertFalse(receiver.isOk());
		receiver.useOk();
		assertTrue(receiver.isOk());
		receiver.unknownReasonUseNotOk();
		assertFalse(receiver.isOk());
		receiver.useOk();
		receiver.notAnActiveAbility();
		assertFalse(receiver.isOk());
		receiver.useOk();
		receiver.missingRequirement(War3ID.fromString("hfoo"), 2);
		assertFalse(receiver.isOk());
		receiver.useOk();
		receiver.missingHeroLevelRequirement(3);
		assertFalse(receiver.isOk());
		receiver.useOk();
		receiver.noHeroSkillPointsAvailable();
		assertFalse(receiver.isOk());
		receiver.useOk();
		receiver.techtreeMaximumReached();
		assertFalse(receiver.isOk());
		receiver.useOk();
		receiver.techItemAlreadyInProgress();
		assertFalse(receiver.isOk());
		receiver.useOk();
		receiver.disabled();
		assertFalse(receiver.isOk());
		receiver.useOk();
		receiver.cooldownNotYetReady(1f, 2f);
		assertFalse(receiver.isOk());
		receiver.useOk();
		receiver.noChargesRemaining();
		assertFalse(receiver.isOk());
		receiver.useOk();
		receiver.activationCheckFailed("Nogold");
		assertFalse(receiver.isOk());
		assertNotNull(BooleanAbilityActivationReceiver.INSTANCE);
	}

	@Test
	public void booleanTargetCheckReceiverResetsAndReportsTargetable() {
		final BooleanAbilityTargetCheckReceiver<String> receiver = BooleanAbilityTargetCheckReceiver
				.getInstance();
		assertFalse(receiver.isTargetable());
		assertSame(receiver, receiver.reset());
		receiver.targetOk("target");
		assertTrue(receiver.isTargetable());
		receiver.notAnActiveAbility();
		assertFalse(receiver.isTargetable());
		receiver.targetOk("target");
		receiver.orderIdNotAccepted();
		assertFalse(receiver.isTargetable());
		receiver.targetOk("target");
		receiver.targetCheckFailed("Nogold");
		assertFalse(receiver.isTargetable());
	}

	@Test
	public void errorKeyEnumMatchesCommandStringConstants() {
		assertEquals("Nofood", CommandStringErrorKeysEnum.NOT_ENOUGH_FOOD.getKey());
		assertEquals("Nogold", CommandStringErrorKeysEnum.NOT_ENOUGH_GOLD.getKey());
		assertEquals("Cooldown", CommandStringErrorKeysEnum.SPELL_IS_NOT_READY_YET.getKey());
		assertEquals("Inventoryfull", CommandStringErrorKeysEnum.INVENTORY_IS_FULL.getKey());
		assertEquals(CommandStringErrorKeys.NOT_ENOUGH_GOLD,
				CommandStringErrorKeysEnum.NOT_ENOUGH_GOLD.getKey());
		assertEquals(CommandStringErrorKeys.UNABLE_TO_LOAD_TARGET,
				CommandStringErrorKeysEnum.UNABLE_TO_LOAD_TARGET.getKey());
		assertTrue(CommandStringErrorKeysEnum.values().length > 100);
	}
}
