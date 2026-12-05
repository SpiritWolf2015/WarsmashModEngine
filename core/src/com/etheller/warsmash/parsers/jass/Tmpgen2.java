package com.etheller.warsmash.parsers.jass;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.util.Scanner;

public class Tmpgen2 {
	private static final Logger LOGGER = LogManager.getLogger(Tmpgen2.class);


	public static void main(final String[] args) {
		// final HandleJassType eventType = globals.registerHandleType("event");

		final Scanner scanner = new Scanner(System.in);
		while (scanner.hasNextLine()) {
			final String line = scanner.nextLine();
			final String[] splitLine = line.trim().split("\\s+");
			if (line.trim().startsWith("//")) {
				LOGGER.info(line);
			}
			else {
				if (splitLine.length > 3) {
					LOGGER.info(splitLine[2] + ",");
				}
				else {
					LOGGER.info("");
				}
			}
		}

	}

}
