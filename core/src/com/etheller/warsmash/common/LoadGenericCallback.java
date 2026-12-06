package com.etheller.warsmash.common;

import java.io.InputStream;

public interface LoadGenericCallback {
	Object call(InputStream data); // 待办：类型标注
}
