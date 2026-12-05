package com.etheller.warsmash.viewer5;


public class AudioContextAudioPanner2 extends AudioPanner {
	private final AudioContext outer;

	public AudioContextAudioPanner2(final AudioContext outer, final AudioContext.Listener listener) {
		super(listener);
		this.outer = outer;
	}

				@Override
				public void connect(final AudioDestination destination) {
				}
			}
