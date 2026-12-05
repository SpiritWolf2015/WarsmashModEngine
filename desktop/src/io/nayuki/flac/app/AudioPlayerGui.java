package io.nayuki.flac.app;
import static io.nayuki.flac.app.SeekableFlacPlayerGui.*;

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

	 final class AudioPlayerGui {
		
		/*-- Fields --*/
		
		public AudioPlayerGuiListener listener;
		JSlider slider;
		BasicSliderUI sliderUi;
		
		
		/*-- Constructor --*/
		
		public AudioPlayerGui(String windowTitle) {
			// Create and configure slider
			slider = new JSlider(SwingConstants.HORIZONTAL, 0, 10000, 0);
			sliderUi = new MetalSliderUI();
			slider.setUI(sliderUi);
			slider.setPreferredSize(new Dimension(800, 50));
			slider.addMouseListener(new SeekableFlacPlayerGuiAnon904(this, listener, slider));
			slider.addMouseMotionListener(new SeekableFlacPlayerGuiAnon903(this));
			
			// Create and configure frame (window)
			JFrame frame = new JFrame(windowTitle);
			frame.add(slider);
			frame.pack();
			frame.addWindowListener(new SeekableFlacPlayerGuiAnon902(listener));
			frame.setResizable(false);
			frame.setVisible(true);
		}
		
		
		/*-- Methods --*/
		
		public void setPosition(double t) {
			if (Double.isNaN(t))
				return;
			final double val = Math.max(Math.min(t, 1), 0);
			SwingUtilities.invokeLater(new SeekableFlacPlayerGuiAnon901(slider, val));
		}
		
		
		void moveSlider(MouseEvent ev) {
			slider.setValue(sliderUi.valueForXPosition(ev.getX()));
		}
		
		
		/*-- Helper interface --*/
		

		
	}
