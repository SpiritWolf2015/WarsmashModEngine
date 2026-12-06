package io.nayuki.flac.encode;
import static io.nayuki.flac.encode.SubframeEncoder.*;

import java.io.IOException;
import java.util.Objects;

	public  final class SearchOptions {

		/*-- Fields --*/

		// 固定预测模式下要测试的阶数范围，可能为空。
		// The values satisfy (minFixedOrder = maxFixedOrder = -1) || (0 <= minFixedOrder <= maxFixedOrder <= 4).
		public final int minFixedOrder;
		public final int maxFixedOrder;

		// The range of orders to test for linear predictive coding (LPC) mode, possibly none.
		// The values satisfy (minLpcOrder = maxLpcOrder = -1) || (1 <= minLpcOrder <= maxLpcOrder <= 32).
		// 注意 FLAC 子集格式要求 sampleRate 不超过 48000 时 maxLpcOrder 不超过 12。
		public final int minLpcOrder;
		public final int maxLpcOrder;

		// 有多少个 LPC 系数变量会同时按向上与向下取整测试。
		// 范围 [0, 30]。注意每增加 1 都会使搜索时间翻倍！
		public final int lpcRoundVariables;

		// Rice 编码所用的最大分区阶数，最小值不可配置、恒为 0。
		// 范围 [0, 15]。注意 FLAC 子集格式要求 maxRiceOrder 不超过 8。
		public final int maxRiceOrder;


		/*-- Constructors --*/

		// 按给定数值构造搜索选项对象，
		// 当且仅当它们不合理时抛 IllegalArgumentException。
		public SearchOptions(int minFixedOrder, int maxFixedOrder, int minLpcOrder, int maxLpcOrder, int lpcRoundVars, int maxRiceOrder) {
			// 检查参数范围
			if ((minFixedOrder != -1 || maxFixedOrder != -1) &&
					!(0 <= minFixedOrder && minFixedOrder <= maxFixedOrder && maxFixedOrder <= 4))
				throw new IllegalArgumentException();
			if ((minLpcOrder != -1 || maxLpcOrder != -1) &&
					!(1 <= minLpcOrder && minLpcOrder <= maxLpcOrder && maxLpcOrder <= 32))
				throw new IllegalArgumentException();
			if (lpcRoundVars < 0 || lpcRoundVars > 30)
				throw new IllegalArgumentException();
			if (maxRiceOrder < 0 || maxRiceOrder > 15)
				throw new IllegalArgumentException();

			// 把参数复制到字段
			this.minFixedOrder = minFixedOrder;
			this.maxFixedOrder = maxFixedOrder;
			this.minLpcOrder = minLpcOrder;
			this.maxLpcOrder = maxLpcOrder;
			this.lpcRoundVariables = lpcRoundVars;
			this.maxRiceOrder = maxRiceOrder;
		}


		/* -- 推荐默认值常量 -- */

		// 注意这些常量仅为方便而设，对 API 稳定性几乎不作承诺。
		// 例如并不保证搜索选项名称的整体集合，
		// 或各搜索选项的取值在版本之间保持不变。
		// 即便某个搜索选项在各代码版本中保持相同取值，底层编码器实现
		// 可能发生变化，使编码输出在不同版本之间不是逐位一致或大小一致。
		// 因此，应把这些搜索选项视为强烈影响 FLAC 编码输出的建议，
		// 而*不是*对"相同音频数据与相同选项永远产生相同结果"的硬性保证。

		// 这些搜索范围符合 FLAC 子集格式。
		public static final SearchOptions SUBSET_ONLY_FIXED = new SearchOptions(0, 4, -1, -1, 0, 8);
		public static final SearchOptions SUBSET_MEDIUM     = new SearchOptions(0, 1,  2,  8, 0, 5);
		public static final SearchOptions SUBSET_BEST       = new SearchOptions(0, 1,  2, 12, 0, 8);
		public static final SearchOptions SUBSET_INSANE     = new SearchOptions(0, 4,  1, 12, 4, 8);

		// These cannot guarantee that an encoded file conforms to the FLAC subset (i.e. they are lax).
		public static final SearchOptions LAX_MEDIUM = new SearchOptions(0, 1, 2, 22, 0, 15);
		public static final SearchOptions LAX_BEST   = new SearchOptions(0, 1, 2, 32, 0, 15);
		public static final SearchOptions LAX_INSANE = new SearchOptions(0, 1, 2, 32, 4, 15);

	}
