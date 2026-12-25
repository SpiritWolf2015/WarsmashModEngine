package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.neutral.tinker;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.CAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.GetAbilityByRawcodeVisitor;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.AbilityGenericSingleIconPassiveAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.generic.CLevelingAbility;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.skills.util.CBuffSpellArt;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.CAbilityType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl.CAbilityTypeEngineeringUpgrade;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilities.types.impl.CAbilityTypeEngineeringUpgradeLevelData;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.combat.attacks.CUnitAttack;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuff;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.unit.NonStackingStatBuffType;

/** 职责：地精修补匠「工程学升级」的被动能力，按等级给单位加移速与攻击加成、挂标记 buff，并替换梯度中列出的技能。
 * 本项目 CAbility 无 setHero/isHero、CAbilityHero 无已学技能列表，且单位添加技能时无替换钩子，因此技能替换不维护英雄学习列表、
 * 不迁移英雄标记，后加入的技能也不会自动被替换；resolve / onAbilityAdded 保留为静态方法供后续接线，属近似移植。 */
public class CAbilityEngineeringUpgrade extends AbilityGenericSingleIconPassiveAbility {
	private static final String SPEED_KEY = "engineeringUpgrade";

	private final CAbilityTypeEngineeringUpgrade type;
	private CUnit unit;
	private int appliedLevel;
	private NonStackingStatBuff speedBuff;
	private int appliedDamage;
	private CBuffSpellArt buff;

	public CAbilityEngineeringUpgrade(final int handleId, final War3ID code, final War3ID alias,
			final CAbilityTypeEngineeringUpgrade type) {
		super(code, alias, handleId);
		this.type = type;
	}

	@Override
	public void onAdd(final CSimulation game, final CUnit unit) {
		this.unit = unit;
		apply(game, getLevel());
	}

	@Override
	public void onRemove(final CSimulation game, final CUnit unit) {
		apply(game, 0);
		this.unit = null;
	}

	@Override
	public void setLevel(final CSimulation simulation, final CUnit unit, final int level) {
		super.setLevel(simulation, unit, level);
		if (this.unit != null) {
			apply(simulation, level);
		}
	}

	private void addDamageBonus(final CUnit unit) {
		for (final CUnitAttack attack : unit.getUnitSpecificAttacks()) {
			attack.setTemporaryDamageBonus(attack.getTemporaryDamageBonus() + this.appliedDamage);
		}
	}

	/** 单位类型变更后攻击是全新副本，需要重新叠加已生效的伤害加成。 */
	@Override
	public void onSetUnitType(final CSimulation game, final CUnit unit) {
		addDamageBonus(unit);
	}

	/** 先撤销上一等级的全部效果，再按目标等级重新应用加成与技能替换，保证等级升降可逆。 */
	private void apply(final CSimulation game, final int level) {
		final CUnit unit = this.unit;
		if (this.speedBuff != null) {
			unit.removeNonStackingStatBuff(this.speedBuff);
			this.speedBuff = null;
		}
		if (this.appliedDamage != 0) {
			for (final CUnitAttack attack : unit.getUnitSpecificAttacks()) {
				attack.setTemporaryDamageBonus(attack.getTemporaryDamageBonus() - this.appliedDamage);
			}
			this.appliedDamage = 0;
		}
		if (this.buff != null) {
			unit.remove(game, this.buff);
			this.buff = null;
		}
		this.appliedLevel = level;
		if (level > 0) {
			final CAbilityTypeEngineeringUpgradeLevelData data = this.type.getLevel(level);
			if (data.getMoveSpeedBonus() != 0) {
				this.speedBuff = new NonStackingStatBuff(NonStackingStatBuffType.MVSPDPCT, SPEED_KEY,
						data.getMoveSpeedBonus());
				unit.addNonStackingStatBuff(this.speedBuff);
			}
			if (data.getDamageBonus() != 0) {
				this.appliedDamage = data.getDamageBonus();
				addDamageBonus(unit);
			}
			if (data.getBuffId() != null) {
				this.buff = new CBuffSpellArt(game.getHandleIdAllocator().createId(), data.getBuffId(), true, true);
				unit.add(game, this.buff);
			}
		}
		for (final List<War3ID> ladder : this.type.getLadders()) {
			final War3ID target = ladder.get(Math.min(level, ladder.size() - 1));
			for (final War3ID rung : ladder) {
				if (!rung.equals(target)) {
					swap(game, unit, rung, target);
				}
			}
		}
	}

	/** 返回某技能 id 在当前升级等级下应呈现的替代 id；不在任何梯度中的 id 原样返回。 */
	private War3ID resolveHere(final War3ID id) {
		for (final List<War3ID> ladder : this.type.getLadders()) {
			if (ladder.contains(id)) {
				return ladder.get(Math.min(this.appliedLevel, ladder.size() - 1));
			}
		}
		return id;
	}

	/** 移除旧技能、创建替代技能并沿用原等级；若替代技能已存在则只移除旧技能，避免重复添加。 */
	private static void swap(final CSimulation game, final CUnit unit, final War3ID from, final War3ID to) {
		final CLevelingAbility old = unit.getAbility(GetAbilityByRawcodeVisitor.getInstance().reset(from));
		if (old == null) {
			return;
		}
		final int level = old.getLevel();
		unit.remove(game, old);
		if (unit.getAbility(GetAbilityByRawcodeVisitor.getInstance().reset(to)) != null) {
			return;
		}
		final CAbility replacement = game.getAbilityData().createAbility(to, game.getHandleIdAllocator().createId());
		unit.add(game, replacement);
		if ((level > 1) && (replacement instanceof CLevelingAbility)) {
			final CAbilityType<?> replacementType = game.getAbilityData().getAbilityType(to);
			if (replacementType != null) {
				replacementType.setLevel(game, unit, (CLevelingAbility) replacement, level);
			} else {
				((CLevelingAbility) replacement).setLevel(game, unit, level);
			}
		}
	}

	/** 查询单位上工程学升级对某技能 id 的解析结果；当前未由单位技能接入，供后续接线使用。 */
	public static War3ID resolve(final CUnit unit, final War3ID id) {
		for (final CAbility ability : unit.getAbilities()) {
			if (ability instanceof CAbilityEngineeringUpgrade) {
				final War3ID resolved = ((CAbilityEngineeringUpgrade) ability).resolveHere(id);
				if (!resolved.equals(id)) {
					return resolved;
				}
			}
		}
		return id;
	}

	/** 单位新增技能时立即按已有升级替换；当前未由单位技能接入，供后续接线使用。 */
	public static void onAbilityAdded(final CSimulation game, final CUnit unit, final CAbility added) {
		if (added instanceof CAbilityEngineeringUpgrade) {
			return;
		}
		final War3ID alias = added.getAlias();
		for (final CAbility ability : new ArrayList<>(unit.getAbilities())) {
			if (ability instanceof CAbilityEngineeringUpgrade) {
				final War3ID target = ((CAbilityEngineeringUpgrade) ability).resolveHere(alias);
				if (!target.equals(alias)) {
					swap(game, unit, alias, target);
					return;
				}
			}
		}
	}
}
