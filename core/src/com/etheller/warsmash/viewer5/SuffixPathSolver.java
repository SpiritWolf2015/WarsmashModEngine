package com.etheller.warsmash.viewer5;

public class SuffixPathSolver implements PathSolver {
	@Override
	public SolvedPath solve(final String src, final Object solverParams) {
		return new SolvedPath(src, src.substring(src.lastIndexOf('.')), true);
	}
}
