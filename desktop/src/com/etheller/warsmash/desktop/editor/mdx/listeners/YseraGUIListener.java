package com.etheller.warsmash.desktop.editor.mdx.listeners;

import com.etheller.warsmash.util.SubscriberSetNotifier;
import com.hiveworkshop.rms.parsers.mdlx.MdlxModel;

public interface YseraGUIListener {
	void openModel(MdlxModel model);

	// 大概需要重绘
	void stateChanged();


}
