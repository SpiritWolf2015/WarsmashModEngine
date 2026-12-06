package com.etheller.warsmash.viewer5.handlers.w3x.simulation;

/** 这个类与 WC3 分配句柄 ID 的方式毫无相似之处。要支持 TimerUtils 那套疯狂用法，大概必须改掉它，因为我忘了其原理，但知道它会对句柄 ID 做减法。
 */
public class HandleIdAllocator {
	private int next = 3412532; // 无意义的数值

	public int createId() {
		return this.next++;
	}
}
