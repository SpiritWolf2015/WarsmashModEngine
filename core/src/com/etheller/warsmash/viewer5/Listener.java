package com.etheller.warsmash.viewer5;
import static com.etheller.warsmash.viewer5.AudioContext.*;


	public  interface Listener {

		float getX();

		float getY();

		float getZ();

		public void setPosition(final float x, final float y, final float z);

		public void setOrientation(final float forwardX, final float forwardY, final float forwardZ, final float upX,
				final float upY, final float upZ);

		boolean is3DSupported();

		Listener DO_NOTHING = new AudioContextAnon701();
	}
