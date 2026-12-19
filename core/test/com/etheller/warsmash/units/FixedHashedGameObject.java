package com.etheller.warsmash.units;

/** 职责：为哈希游戏对象本体的名称与字段契约提供不覆盖 getName 的具名内存实现。 */
public class FixedHashedGameObject extends HashedGameObject {

	public FixedHashedGameObject(final String id, final ObjectData table) {
		super(id, table);
	}

	@Override
	public String getLegacyName() {
		return "custom_" + this.id;
	}
}
