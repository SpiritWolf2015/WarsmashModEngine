package com.etheller.interpreter.ast.execution.instruction;

import com.etheller.interpreter.ast.execution.JassThread;

public class DoNothingInstruction implements JassInstruction {
	public static final DoNothingInstruction INSTANCE = new DoNothingInstruction();

	// 创建它是为直接对应现有代码中的 `DoNothingStatement`，
	// 但我一时想不起它到底为何存在。
	// 若以后认为此类不必要，可随意删除

	@Override
	public void run(final JassThread thread) {
	}

}
