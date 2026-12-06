package com.etheller.warsmash.parsers.jass.triggers;

import java.util.EnumSet;

import com.etheller.interpreter.ast.util.CExtensibleHandleAbstract;
import com.etheller.interpreter.ast.util.CHandle;

/** 这描述了一个暴露给 jass 世界的枚举集合，使其具备句柄 ID 与可扩展属性。性能上很糟：它会分配一个 "JassStructValue"，指向 "parent" 即 "HandleJassValue"，后者把类型与值组合起来，其值又是 "EnumSetHandle"，再往下才真正持有 Java 实现中的成员 "enumSet"。可见为了附加语言特性我们制造了太多多余垃圾，也许以后有人会清理。@param <E> 为枚举类型 */
public class EnumSetHandle<E extends Enum<E>> extends CExtensibleHandleAbstract implements CHandle {
	private final int handleId;
	private final EnumSet<E> enumSet;

	public EnumSetHandle(final int handleId, final EnumSet<E> enumSet) {
		this.handleId = handleId;
		this.enumSet = enumSet;
	}

	@Override
	public int getHandleId() {
		return this.handleId;
	}

	public EnumSet<E> getEnumSet() {
		return this.enumSet;
	}
}
