package io.nayuki.flac.encode;

import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;

public class LinearPredictiveEncoderAnon901 implements Comparator<Integer> {
	private final double[] residues;

	public LinearPredictiveEncoderAnon901(final double[] residues) {
		this.residues = residues;
	}

				public int compare(Integer x, Integer y) {
					return Double.compare(this.residues[y], this.residues[x]);
				}
			}
