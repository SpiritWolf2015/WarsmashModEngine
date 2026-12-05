package com.etheller.warsmash.viewer5.handlers.w3x;
import static com.etheller.warsmash.viewer5.handlers.w3x.AnimationTokens.*;

import com.etheller.interpreter.ast.util.CHandle;

	public  enum PrimaryTag implements CHandle {
		ATTACK,
		BIRTH,
//		CINEMATIC,
		DEATH,
		DECAY,
		DISSIPATE,
		MORPH,
		PORTRAIT,
		SLEEP,
//		SPELL,
		STAND,
		WALK;

		@Override
		public int getHandleId() {
			return ordinal();
		}

		public static final PrimaryTag[] VALUES = values();
	}
