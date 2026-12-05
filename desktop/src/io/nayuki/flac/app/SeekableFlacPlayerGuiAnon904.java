package io.nayuki.flac.app;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.swing.JFrame;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicSliderUI;
import javax.swing.plaf.metal.MetalSliderUI;
import io.nayuki.flac.common.StreamInfo;
import io.nayuki.flac.decode.FlacDecoder;

public class SeekableFlacPlayerGuiAnon904 extends MouseAdapter {
	private final SeekableFlacPlayerGui.AudioPlayerGui outer;
	private final SeekableFlacPlayerGui.AudioPlayerGui.Listener listener;
	private final JSlider slider;

	public SeekableFlacPlayerGuiAnon904(final SeekableFlacPlayerGui.AudioPlayerGui outer, final SeekableFlacPlayerGui.AudioPlayerGui.Listener listener, final JSlider slider) {
		this.outer = outer;
		this.listener = listener;
		this.slider = slider;
	}

				public void mousePressed(MouseEvent ev) {
					this.outer.moveSlider(ev);
				}
				public void mouseReleased(MouseEvent ev) {
					this.outer.moveSlider(ev);
					this.listener.seekRequested((double)this.slider.getValue() / this.slider.getMaximum());
				}
			}
