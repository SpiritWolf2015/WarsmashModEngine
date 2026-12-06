package com.hiveworkshop.blizzard.casc.vfs;

import java.util.List;

/** 前缀节点为其它节点生成路径前缀。
 */
public class PrefixNode extends PathNode {
	/** 本节点作为其前缀的子节点数组。
	 */
	private final PathNode[] nodes;

	protected PrefixNode(final List<byte[]> pathFragments, final List<PathNode> nodes) {
		super(pathFragments);
		this.nodes = nodes.toArray(new PathNode[0]);
	}
	
	public int getNodeCount() {
		return nodes.length;
	}
	
	public PathNode getNode(final int index) {
		return nodes[index];
	}
}
