package com.etheller.warsmash.viewer5.handlers.w3x.ui;

import com.badlogic.gdx.audio.Music;

public interface MusicPlayer {
	public void update();

	public void setMusicPosition(int positionMSecs);

	public void stopMusic();

	public Music setDefaultMusic(String musicField, boolean random, int index);

	public Music playDefaultMusic();

	public Music playMusicEx(String musicField, boolean random, int index, int fromMSecs, int fadeInMSecs);

	public void resumeMusic();

	public void setVolume(int volume);

	MusicPlayer DO_NOTHING = new MusicPlayerAnon701();
}
