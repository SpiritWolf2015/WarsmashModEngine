package com.etheller.warsmash.viewer5.handlers.mdx;
import static com.etheller.warsmash.viewer5.handlers.mdx.Light.*;

import com.hiveworkshop.rms.parsers.mdlx.AnimationMap;
import com.hiveworkshop.rms.parsers.mdlx.MdlxLight;

	public  enum Type {
		// Omnidirectional light used for in-game sun
		OMNIDIRECTIONAL,
		// Directional light used for torches in the game world, and similar objects
		// that "glow"
		DIRECTIONAL,
		// Directional ambient light used for torches in the game world, and similar
		// objects that "glow"
		AMBIENT;
	}
