package io.nayuki.flac.encode;
import static io.nayuki.flac.encode.SubframeEncoder.*;

import java.io.IOException;
import java.util.Objects;

	public  final class SearchOptions {
		
		/*-- Fields --*/
		
		// The range of orders to test for fixed prediction mode, possibly none.
		// The values satisfy (minFixedOrder = maxFixedOrder = -1) || (0 <= minFixedOrder <= maxFixedOrder <= 4).
		public final int minFixedOrder;
		public final int maxFixedOrder;
		
		// The range of orders to test for linear predictive coding (LPC) mode, possibly none.
		// The values satisfy (minLpcOrder = maxLpcOrder = -1) || (1 <= minLpcOrder <= maxLpcOrder <= 32).
		// Note that the FLAC subset format requires maxLpcOrder <= 12 when sampleRate <= 48000.
		public final int minLpcOrder;
		public final int maxLpcOrder;
		
		// How many LPC coefficient variables to try rounding both up and down.
		// In the range [0, 30]. Note that each increase by one will double the search time!
		public final int lpcRoundVariables;
		
		// The maximum partition order used in Rice coding. The minimum is not configurable and always 0.
		// In the range [0, 15]. Note that the FLAC subset format requires maxRiceOrder <= 8.
		public final int maxRiceOrder;
		
		
		/*-- Constructors --*/
		
		// Constructs a search options object based on the given values,
		// throwing an IllegalArgumentException if and only if they are nonsensical.
		public SearchOptions(int minFixedOrder, int maxFixedOrder, int minLpcOrder, int maxLpcOrder, int lpcRoundVars, int maxRiceOrder) {
			// Check argument ranges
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
			
			// Copy arguments to fields
			this.minFixedOrder = minFixedOrder;
			this.maxFixedOrder = maxFixedOrder;
			this.minLpcOrder = minLpcOrder;
			this.maxLpcOrder = maxLpcOrder;
			this.lpcRoundVariables = lpcRoundVars;
			this.maxRiceOrder = maxRiceOrder;
		}
		
		
		/*-- Constants for recommended defaults --*/
		
		// Note that these constants are for convenience only, and offer little promises in terms of API stability.
		// For example, there is no expectation that the set of search option names as a whole,
		// or the values of each search option will remain the same from version to version.
		// Even if a search option retains the same value across code versions, the underlying encoder implementation
		// can change in such a way that the encoded output is not bit-identical or size-identical across versions.
		// Therefore, treat these search options as suggestions that strongly influence the encoded FLAC output,
		// but *not* as firm guarantees that the same audio data with the same options will forever produce the same result.
		
		// These search ranges conform to the FLAC subset format.
		public static final SearchOptions SUBSET_ONLY_FIXED = new SearchOptions(0, 4, -1, -1, 0, 8);
		public static final SearchOptions SUBSET_MEDIUM     = new SearchOptions(0, 1,  2,  8, 0, 5);
		public static final SearchOptions SUBSET_BEST       = new SearchOptions(0, 1,  2, 12, 0, 8);
		public static final SearchOptions SUBSET_INSANE     = new SearchOptions(0, 4,  1, 12, 4, 8);
		
		// These cannot guarantee that an encoded file conforms to the FLAC subset (i.e. they are lax).
		public static final SearchOptions LAX_MEDIUM = new SearchOptions(0, 1, 2, 22, 0, 15);
		public static final SearchOptions LAX_BEST   = new SearchOptions(0, 1, 2, 32, 0, 15);
		public static final SearchOptions LAX_INSANE = new SearchOptions(0, 1, 2, 32, 4, 15);
		
	}
