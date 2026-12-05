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

public class ExceptionPopup {
	static final Logger LOGGER = LogManager.getLogger(ExceptionPopup.class);

	public static void display(final Throwable e) {

		final JTextPane pane = new JTextPane();
		final OutputStream stream = new ExceptionPopupAnon902(pane);
		final PrintStream ps = new PrintStream(stream);
                ps.println("Unknown error occurred:");
                LOGGER.error("Unknown error occurred:", e);
                ps.println(e.toString());
                for (final StackTraceElement element : e.getStackTrace()) {
                        ps.println("\tat " + element);
                }
		JOptionPane.showMessageDialog(null, pane);
	}

	public static void display(final String s, final Exception e) {

		final JTextPane pane = new JTextPane();
		final OutputStream stream = new ExceptionPopupAnon901(pane);
		final PrintStream ps = new PrintStream(stream);
                ps.println(s + ":");
                LOGGER.error(s + ":", e);
                ps.println(e.toString());
                for (final StackTraceElement element : e.getStackTrace()) {
                        ps.println("\tat " + element);
                }
		JOptionPane.showMessageDialog(null, pane);
	}
}
