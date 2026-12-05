package com.etheller.warsmash.parsers.jass;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.util.Scanner;

public class Tmpgen {
	private static final Logger LOGGER = LogManager.getLogger(Tmpgen.class);


	public static void main(final String[] args) {
		// final HandleJassType eventType = globals.registerHandleType("event");

		final Scanner scanner = new Scanner(System.in);
		while (scanner.hasNextLine()) {
			final String line = scanner.nextLine();
			if (line.startsWith("type ")) {
				final String[] splitLine = line.split("\\s+");
				LOGGER.info("final HandleJassType " + splitLine[1] + "Type = globals.registerHandleType(\""
						+ splitLine[1] + "\");");
			}
		}

	}

}
