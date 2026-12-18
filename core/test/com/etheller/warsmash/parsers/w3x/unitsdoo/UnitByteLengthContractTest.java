package com.etheller.warsmash.parsers.w3x.unitsdoo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import com.etheller.warsmash.parsers.w3x.w3i.War3MapW3i;
import com.etheller.warsmash.util.War3ID;
import com.google.common.io.LittleEndianDataInputStream;
import com.google.common.io.LittleEndianDataOutputStream;

import org.junit.jupiter.api.Test;

/** 职责：用内存小端流验证预置单位字节长度公式与随机标志、列表分支的写出往返。 */
public class UnitByteLengthContractTest {

	private static LittleEndianDataInputStream emptyStream(final int size) {
		return new LittleEndianDataInputStream(new ByteArrayInputStream(new byte[size]));
	}

	private static Unit populated(final int randomFlag) throws Exception {
		final Unit unit = new Unit();
		unit.setId(War3ID.fromString("hfoo"));
		unit.setRandomFlag(randomFlag);
		final DroppedItemSet dropped = new DroppedItemSet();
		dropped.load(emptyStream(4));
		unit.getDroppedItemSets().add(dropped);
		final InventoryItem item = new InventoryItem();
		item.load(emptyStream(8));
		unit.getItemsInInventory().add(item);
		final ModifiedAbility ability = new ModifiedAbility();
		ability.load(emptyStream(12));
		unit.getModifiedAbilities().add(ability);
		final RandomUnit randomUnit = new RandomUnit();
		randomUnit.load(emptyStream(8));
		unit.getRandomUnitTables().add(randomUnit);
		return unit;
	}

	@Test
	public void byteLengthAccountsForVersionListsAndRandomFlags() throws Exception {
		final Unit unit = new Unit();
		assertEquals(95, unit.getByteLength(7));
		assertEquals(111, unit.getByteLength(8));
		unit.setRandomFlag(1);
		assertEquals(115, unit.getByteLength(8));
		unit.setRandomFlag(2);
		assertEquals(111, unit.getByteLength(8));
		final Unit populated = populated(2);
		assertEquals(111 + 4 + 8 + 12 + 8, populated.getByteLength(8));
		assertEquals(127, populated.getByteLength(7));
	}

	@Test
	public void saveWritesExactlyByteLengthForEveryRandomFlag() throws Exception {
		final War3MapW3i information = new War3MapW3i(null);
		for (int flag = 0; flag <= 2; flag++) {
			final Unit source = populated(flag);
			final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
			final LittleEndianDataOutputStream out = new LittleEndianDataOutputStream(bytes);
			source.save(out, 8, information);
			out.flush();
			assertEquals(source.getByteLength(8), bytes.size());
			final Unit loaded = new Unit();
			loaded.load(new LittleEndianDataInputStream(new ByteArrayInputStream(bytes.toByteArray())), 8,
					information);
			assertEquals(flag, loaded.getRandomFlag());
			assertEquals(War3ID.fromString("hfoo"), loaded.getId());
			assertEquals(1, loaded.getDroppedItemSets().size());
			assertEquals(1, loaded.getItemsInInventory().size());
			assertEquals(1, loaded.getModifiedAbilities().size());
		}
	}
}
