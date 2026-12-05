package mpq;
import static mpq.HashTable.*;



	public  class HashTableEntry{
		public long hash;
		public short locale;
		public short platform;
		public int blockIndex;
		
		// raw constructor
		public HashTableEntry(){
		}
		
		public HashTableEntry(mpq.data.HashTableEntry source){
			hash = source.getHash();
			locale = source.getLocale();
			platform = source.getPlatform();
			blockIndex = source.getBlockIndex();
		}

		public long getHash() {
			return hash;
		}

		public short getLocale() {
			return locale;
		}

		public short getPlatform() {
			return platform;
		}

		public int getBlockIndex() {
			return blockIndex;
		}

		
	}
