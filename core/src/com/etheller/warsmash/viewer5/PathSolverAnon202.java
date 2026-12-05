package com.etheller.warsmash.viewer5;


public class PathSolverAnon202 implements PathSolver {

	public PathSolverAnon202() {
	}

	@Override
	public SolvedPath solve(final String src, final Object solverParams) {
			final int dotIndex = src.lastIndexOf('.');
			if ((dotIndex == -1)) {
				throw new IllegalStateException("unable to resolve: " + src);
			}
			return new SolvedPath(src, src.substring(dotIndex), true);
			}
}
