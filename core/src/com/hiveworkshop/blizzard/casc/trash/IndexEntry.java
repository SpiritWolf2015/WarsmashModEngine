package com.hiveworkshop.blizzard.casc.trash;
import static com.hiveworkshop.blizzard.casc.trash.LocalIndexFile.*;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import com.hiveworkshop.ReteraCASCUtils;
import com.hiveworkshop.blizzard.casc.nio.HashMismatchException;
import com.hiveworkshop.blizzard.casc.nio.LittleHashBlockProcessor;
import com.hiveworkshop.lang.Hex;

	public  class IndexEntry {
		byte[] key;
		long dataOffset;
		long fileSize;

		@Override
		public String toString() {
			final StringBuilder builder = new StringBuilder();
			builder.append("IndexEntry{key=0x");
			Hex.stringBufferAppendHex(builder, key);
			builder.append(", dataOffset=");
			builder.append(dataOffset);
			builder.append(", fileSize=");
			builder.append(fileSize);
			builder.append("}");

			return builder.toString();
		}

		public long getDataOffset() {
			return dataOffset;
		}

		public long getFileSize() {
			return fileSize;
		}

		public String getKeyString() {
			final StringBuilder builder = new StringBuilder();
			Hex.stringBufferAppendHex(builder, key);
			return builder.toString();
		}

		public boolean compareKey(final byte[] otherKey) {
			return ReteraCASCUtils.arraysEquals(key, 0, key.length, otherKey, 0, key.length);
		}
	}
