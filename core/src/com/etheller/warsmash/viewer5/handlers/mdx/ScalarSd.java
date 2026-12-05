package com.etheller.warsmash.viewer5.handlers.mdx;

import com.etheller.warsmash.util.RenderMathUtils;
import com.hiveworkshop.rms.parsers.mdlx.timeline.MdlxTimeline;

public class ScalarSd extends Sd<float[]> {

	public ScalarSd(final MdxModel model, final MdlxTimeline<float[]> timeline) {
		super(model, timeline, SdArrayDescriptor.FLOAT_ARRAY);
	}

	@Override
	protected float[] convertDefaultValue(final float[] defaultValue) {
		return defaultValue;
	}

	@Override
	protected void copy(final float[] out, final float[] value) {
		out[0] = value[0];
	}

	@Override
	protected void interpolate(final float[] out, final float[][] values, final float[][] inTans,
			final float[][] outTans, final int start, final int end, final float t) {
		final float startValue = values[start][0];

				{
			final Object _sw42 = this.interpolationType;
				if ((((Number) _sw42).intValue() == 0)) {

								out[0] = startValue;


				}
				else if ((((Number) _sw42).intValue() == 1)) {

								out[0] = RenderMathUtils.lerp(startValue, values[end][0], t);


				}
				else if ((((Number) _sw42).intValue() == 2)) {

								out[0] = RenderMathUtils.hermite(startValue, (start < outTans.length) ? outTans[start][0] : 0f,
										(start < inTans.length) ? inTans[end][0] : 0f, values[end][0], t);


				}
				else if ((((Number) _sw42).intValue() == 3)) {

								out[0] = RenderMathUtils.bezier(startValue, (start < outTans.length) ? outTans[start][0] : 0f,
										(start < inTans.length) ? inTans[end][0] : 0f, values[end][0], t);


				}
		}

	}

}
