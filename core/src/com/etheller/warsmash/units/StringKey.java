package com.etheller.warsmash.units;

/** 一个可哈希的 String 包装对象，可用作哈希表的键，作为键时忽略大小写——但直接取其值时会记住原始大小写。游戏需要它：在编辑器里向用户展示字符串原始大小写，同时以不区分大小写的方式做映射查找。@author Eric */
public final class StringKey {
	private final String string;

	public StringKey(final String string) {
		this.string = string;
	}

	public String getString() {
		return this.string;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (prime * result) + ((this.string.toLowerCase() == null) ? 0 : this.string.toLowerCase().hashCode());
		return result;
	}

	@Override
	public boolean equals(final Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		final StringKey other = (StringKey) obj;
		if (this.string == null) {
			if (other.string != null) {
				return false;
			}
		}
		else if (!this.string.equalsIgnoreCase(other.string)) {
			return false;
		}
		return true;
	}
}