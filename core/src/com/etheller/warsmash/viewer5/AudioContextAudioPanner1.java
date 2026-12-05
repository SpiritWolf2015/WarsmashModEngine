package com.etheller.warsmash.viewer5;


public class AudioContextAudioPanner1 extends AudioPanner {
	private final AudioContext outer;

	public AudioContextAudioPanner1(final AudioContext outer, final AudioContext.Listener listener) {
		super(listener);
		this.outer = outer;
	}

				@Override
				public void connect(final AudioDestination destination) {
				}

				@Override
				public boolean isWithinListenerDistance() {
					return true;
				}
			}
