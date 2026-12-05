package com.etheller.warsmash.datasources;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public class FolderDataSourceAnon901 implements Consumer<Path> {
	private final FolderDataSource outer;
	private final Path folderPath;

	public FolderDataSourceAnon901(final FolderDataSource outer, final Path folderPath) {
		this.outer = outer;
		this.folderPath = folderPath;
	}

				@Override
				public void accept(final Path t) {
					this.outer.listfile.add(this.folderPath.relativize(t).toString());
				}
			}
