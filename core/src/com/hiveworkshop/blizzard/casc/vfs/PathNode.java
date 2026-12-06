package com.hiveworkshop.blizzard.casc.vfs;

import java.util.List;

/** 表示路径节点。路径节点可以是前缀节点或文件节点。
 */
public abstract class PathNode {
	/** 路径片段数组。每个片段代表路径字符串的一部分。由于可能存在多字节编码，不能假定每个片段都能拼成合法字符串。
	 */
	private final byte[][] pathFragments;

	protected PathNode(final List<byte[]> pathFragments) {
		this.pathFragments = pathFragments.toArray(new byte[0][]);
	}
	
	public int getPathFragmentCount() {
		return pathFragments.length;
	}
	
	public byte[] getFragment(final int index) {
		return pathFragments[index];
	}
}
