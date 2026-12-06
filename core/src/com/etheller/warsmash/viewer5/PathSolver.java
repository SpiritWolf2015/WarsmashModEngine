package com.etheller.warsmash.viewer5;

public interface PathSolver {
	SolvedPath solve(String src, Object solverParams);

	// 我们一般只用默认的路径解析器。
	// 这些东西原本大概对应 Ghostwolf 的 JavaScript 中
	// 与本 Java 仓库里 DataSource 接口等价的角色。
	// 但我当时不知道，也不确定其用途，所以在其代码的
	// 移植版里保留了它。最终应当移除。
	public static final PathSolver DEFAULT = new PathSolverAnon202();
	public static final PathSolver NOFETCH = new PathSolverAnon201();
}
