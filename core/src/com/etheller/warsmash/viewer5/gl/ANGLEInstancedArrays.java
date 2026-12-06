package com.etheller.warsmash.viewer5.gl;

/** 待办：这是什么？ */
public interface ANGLEInstancedArrays {

	void glVertexAttribDivisorANGLE(int index, int divisor);

	void glDrawArraysInstancedANGLE(int mode, int first, int count, int instanceCount);

	void glDrawElementsInstancedANGLE(int mode, int count, int type, int indicesOffset, int instanceCount);
}
