package com.etheller.interpreter.ast.util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;

public class JassLog {
	private static final Logger LOGGER = LogManager.getLogger(JassLog.class);

	public static PrintStream jassLogWriter;

	public static PrintStream getWriter() {
		if (jassLogWriter == null) {
			new File("Logs").mkdir();
			try {
				jassLogWriter = new PrintStream(
						new FileOutputStream(new File("Logs/" + System.currentTimeMillis() + ".jass.log")));
			}
			catch (final FileNotFoundException e) {
				LOGGER.catching(e);
				jassLogWriter = System.err;
			}
		}
		return jassLogWriter;
	}

	public static void report(final Throwable t) {
                final PrintStream writer = getWriter();
                LOGGER.error("JASS report", t);
                writer.println(t.toString());
                for (final StackTraceElement element : t.getStackTrace()) {
                        writer.println("\tat " + element);
                }
                writer.flush();
	}
}
