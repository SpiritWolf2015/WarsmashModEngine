package com.etheller.warsmash.viewer5;

public class AudioContext {
	private boolean running = false;
	public Listener listener;
	public AudioDestination destination;

	public AudioContext(final Listener listener, final AudioDestination destination) {
		this.listener = listener;
		this.destination = destination;
	}

	public void suspend() {
		this.running = false;
	}

	public boolean isRunning() {
		return this.running;
	}

	public void resume() {
		this.running = true;
	}



	public AudioPanner createPanner() {
		return createPanner(true);
	}

	public AudioPanner createPanner(final boolean stopWhenOutOfRange) {
		if (!stopWhenOutOfRange) {
			return new AudioContextAudioPanner1(this, this.listener);
		}
		else {
			return new AudioContextAudioPanner2(this, this.listener);
		}
	}

	public AudioBufferSource createBufferSource() {
		return new AudioBufferSource();
	}

}
