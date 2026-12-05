package com.etheller.warsmash.datasources;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Predicate;

public class RegularFileFilter implements Predicate<Path> {
	@Override
	public boolean test(final Path path) {
		return Files.isRegularFile(path);
	}
}
