package com.etheller.warsmash.viewer5;


public class AudioContextAnon701 implements AudioContext.Listener {

	public AudioContextAnon701() {
	}

			private float x;
			private float y;
			private float z;

			@Override
			public void setPosition(final float x, final float y, final float z) {
				this.x = x;
				this.y = y;
				this.z = z;
			}

			@Override
			public float getX() {
				return x;
			}

			@Override
			public float getY() {
				return y;
			}

			@Override
			public float getZ() {
				return z;
			}

			@Override
			public void setOrientation(final float forwardX, final float forwardY, final float forwardZ,
					final float upX, final float upY, final float upZ) {

			}

			@Override
			public boolean is3DSupported() {
				return false;
			}
		}
