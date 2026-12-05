package com.etheller.warsmash.desktop.editor.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import javax.swing.JOptionPane;
import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;

public class ExceptionPopupAnon901 extends OutputStream {
	private final JTextPane pane;

	public ExceptionPopupAnon901(final JTextPane pane) {
		this.pane = pane;
	}

			public void updateStreamWith(final String s) {
				final Document doc = this.pane.getDocument();
				try {
					doc.insertString(doc.getLength(), s, null);
				}
				catch (final BadLocationException e) {
					JOptionPane.showMessageDialog(null, "MDL open error popup failed to create info popup.");
					ExceptionPopup.LOGGER.catching(e);
				}
			}

			@Override
			public void write(final int b) throws IOException {
				this.updateStreamWith(String.valueOf((char) b));
			}

			@Override
			public void write(final byte[] b, final int off, final int len) throws IOException {
				this.updateStreamWith(new String(b, off, len));
			}

			@Override
			public void write(final byte[] b) throws IOException {
				this.write(b, 0, b.length);
			}
		}
