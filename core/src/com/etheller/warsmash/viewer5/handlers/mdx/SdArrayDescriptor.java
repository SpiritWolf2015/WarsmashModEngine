package com.etheller.warsmash.viewer5.handlers.mdx;

public interface SdArrayDescriptor<TYPE> {
	SdArrayDescriptor<Object> GENERIC = new SdArrayDescriptorAnon203();
	SdArrayDescriptor<float[]> FLOAT_ARRAY = new SdArrayDescriptorAnon202();
	SdArrayDescriptor<long[]> LONG_ARRAY = new SdArrayDescriptorAnon201();

	TYPE[] create(int size);
}
