package com.etheller.warsmash.viewer5.handlers.mdx;
import static com.etheller.warsmash.viewer5.handlers.mdx.Light.*;

import com.hiveworkshop.rms.parsers.mdlx.AnimationMap;
import com.hiveworkshop.rms.parsers.mdlx.MdlxLight;

	public  enum Type {
		// 用于游戏内太阳的全向光
		OMNIDIRECTIONAL,
		// 用于游戏世界中火把及类似物体的方向光
		// 会"发光"的物体
		DIRECTIONAL,
		// 用于游戏世界中火把及类似物体的方向环境光
		// 会"发光"的物体
		AMBIENT;
	}
