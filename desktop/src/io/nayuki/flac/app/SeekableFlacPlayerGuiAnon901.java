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

public class SeekableFlacPlayerGuiAnon901 implements Runnable {
	private final JSlider slider;
	private final double val;

	public SeekableFlacPlayerGuiAnon901(final JSlider slider, final double val) {
		this.slider = slider;
		this.val = val;
	}

				public void run() {
					if (!this.slider.getValueIsAdjusting())
						this.slider.setValue((int)Math.round(this.val * this.slider.getMaximum()));
				}
			}
