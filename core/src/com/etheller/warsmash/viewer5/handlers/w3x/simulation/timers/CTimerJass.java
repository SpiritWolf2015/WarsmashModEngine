package com.etheller.warsmash.viewer5.handlers.w3x.simulation.timers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.etheller.interpreter.ast.debug.JassException;
import com.etheller.interpreter.ast.execution.JassThread;
import com.etheller.interpreter.ast.scope.GlobalScope;
import com.etheller.interpreter.ast.scope.trigger.Trigger;
import com.etheller.interpreter.ast.util.CExtensibleHandle;
import com.etheller.interpreter.ast.util.CHandle;
import com.etheller.interpreter.ast.value.CodeJassValue;
import com.etheller.interpreter.ast.value.StructJassValue;
import com.etheller.warsmash.parsers.jass.scope.CommonTriggerExecutionScope;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;

public class CTimerJass extends CTimerJassBase implements CExtensibleHandle, CHandle {
	private final int handleId;
	private StructJassValue structJassValue;
	private CodeJassValue handlerFunc;
	private final List<Trigger> eventTriggers = new ArrayList<>();

	public CTimerJass(final int handleId) {
		this.handleId = handleId;
	}

	@Override
	public StructJassValue getStructValue() {
		return this.structJassValue;
	}

	@Override
	public void setStructValue(final StructJassValue value) {
		this.structJassValue = value;
	}

	@Override
	public void setHandlerFunc(final CodeJassValue handlerFunc) {
		this.handlerFunc = handlerFunc;
	}

	@Override
	public void onFire(final CSimulation simulation) {
		final CommonTriggerExecutionScope handlerScope = CommonTriggerExecutionScope.expiringTimer(null, this);
		// 在开头快照这些值……这种写法有泄漏之嫌，之后应改进
		// 更好的方案，但我在 bj_stockUpdateTimer 上遇到了问题
		// 它会
		// 在触发期间修改自身状态，我加这条是作为一种理念上的
		// 保护措施，使得
		// 处理函数不能再给自身追加触发器或改变我们的
		// 当我们……时的行为
		// 只执行到一半。
		final CodeJassValue handlerFunc = this.handlerFunc;
		final List<Trigger> eventTriggers = this.eventTriggers.isEmpty() ? Collections.emptyList()
				: new ArrayList<>(this.eventTriggers);
		final GlobalScope globalScope = simulation.getGlobalScope();
		try {
			if (handlerFunc != null) {
				final JassThread timerThread = globalScope.createThread(handlerFunc, handlerScope);
				globalScope.queueThread(timerThread);
			}
		}
		catch (final Exception e) {
			throw new JassException(globalScope, "Exception during jass timer fire", e);
		}
		for (final Trigger trigger : eventTriggers) {
			final CommonTriggerExecutionScope executionScope = CommonTriggerExecutionScope.expiringTimer(trigger, this);
			globalScope.queueTrigger(null, null, trigger, executionScope, executionScope);
		}
	}

	@Override
	public void addEvent(final Trigger trigger) {
		this.eventTriggers.add(trigger);
	}

	@Override
	public void removeEvent(final Trigger trigger) {
		this.eventTriggers.remove(trigger);
	}

	@Override
	public int getHandleId() {
		return this.handleId;
	}

}
