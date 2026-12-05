package mpq;
import static mpq.BlockTable.*;



	public  class BlockTableEntry{
		public long filePosition;
		public int compressedSize;
		public int fileSize;
		public int flags;
		
		public BlockTableEntry(mpq.data.BlockTableEntry source){
			filePosition = source.getFilePosition();
			compressedSize = source.getCompressedSize();
			fileSize = source.getFileSize();
			flags = source.getFlags();
		}
		
		// raw constructor for data field
		public BlockTableEntry(){
		}

		public int getFilePosition() {
			return (int) filePosition;
		}

		public int getCompressedSize() {
			return compressedSize;
		}

		public int getFileSize() {
			return fileSize;
		}

		public int getFlags() {
			return flags;
		}
		
		public boolean hasFlag(int flag){
			return (flags & flag) != 0;
		}
		
	}
