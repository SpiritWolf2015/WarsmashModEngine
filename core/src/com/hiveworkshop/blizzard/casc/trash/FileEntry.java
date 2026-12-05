package com.hiveworkshop.blizzard.casc.trash;
import static com.hiveworkshop.blizzard.casc.trash.LocalDataFiles.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;
import com.hiveworkshop.blizzard.casc.nio.HashMismatchException;
import com.hiveworkshop.blizzard.casc.nio.MalformedCASCStructureException;
import com.hiveworkshop.lang.Hex;

	public  class FileEntry {
		byte[] key;
		int dataFile;
		long fileOffset;
		long size;
		short flags;

		@Override
		public String toString() {
			final StringBuilder builder = new StringBuilder();
			builder.append("FileEntry{key=0x");
			Hex.stringBufferAppendHex(builder, key);
			builder.append(", dataFile=");
			builder.append(dataFile);
			builder.append(", fileOffset=");
			builder.append(fileOffset);
			builder.append(", size=");
			builder.append(size);
			builder.append(", flags=");
			builder.append(Integer.toBinaryString(flags));
			builder.append("}");

			return builder.toString();
		}

		public boolean hasBLTE() {
			return size > FILE_ENTRY_HEADER_SIZE;
		}
	}
