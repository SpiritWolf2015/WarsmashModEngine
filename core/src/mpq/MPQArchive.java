package mpq;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;

import mpq.compression.Compression;
import mpq.data.FileHeader;
import mpq.data.ArchiveHeader;
import mpq.data.RawArrays;
import mpq.data.UserDataHeader;
import mpq.util.Cryption;

public class MPQArchive {
	private static final Logger LOGGER = LogManager.getLogger(MPQArchive.class);
	
	private long archiveOffset;
	private short blockShift;
	private HashTable hashTable;
	private BlockTable blockTable;
	private short version;
	private long archiveSize;
	
	// 在 SeekableByteChannel 中定位归档头
	private ArchiveHeader locateArchive(SeekableByteChannel in) throws IOException, MPQException{
		// 查找 MPQ 归档头
		// 分配缓冲区与头部解析器
		ByteBuffer buffer = ByteBuffer.allocate(FileHeader.STRUCT_SIZE);
		FileHeader header = new FileHeader(buffer);
		
		// 查找位于 512 字节处的头部
		archiveOffset = in.position() & ~(512 - 1);
		for(;;){
			// 读入可能的头部数据
			in.position(archiveOffset);
			while( buffer.hasRemaining() )
				if( in.read(buffer) == -1 )
					throw new MPQException("channel does not contain a MPQ archive");
			buffer.clear();
			
			// 检查头部合法性
			if( header.getIdentifierInt() == FileHeader.ARCHIVE_IDENTIFIER_INT ) break;
			// 若找到用户数据头，则取出归档头偏移并继续
			else if( header.getIdentifierInt() == FileHeader.USERDATA_IDENTIFIER_INT ){
				ByteBuffer temp = ByteBuffer.allocate(header.getHeaderSize());
				UserDataHeader udheader = new UserDataHeader(temp);
				
				while( temp.hasRemaining() )
					if( in.read(temp) == -1 )
						break;
				
				archiveOffset+= udheader.getArchiveOffset();
				continue;
			}
			
			// 为下一次操作准备缓冲区并跳到下一个 512 字节
			archiveOffset+= 512;
		}
		
		// 加载 MPQ 归档头
		// 分配缓冲区与归档头解析器
		int size = header.getHeaderSize() - FileHeader.STRUCT_SIZE;
		// 给归档头大小设一个合理的 8KB 上限
		if( size > 1 << 13 || size < 0  ) size = 1 << 13;
		buffer = ByteBuffer.allocate(size);
		ArchiveHeader archiveheader = new ArchiveHeader(buffer);
		
		// 读入归档头字节
		while( buffer.hasRemaining() )
			if( in.read(buffer) == -1 )
				break;
		
		return archiveheader;
	}
	
	// 
	private void deserializeHashTable(SeekableByteChannel in, ArchiveHeader archiveheader) throws IOException, MPQException{
		// 反序列化头部
		// version 1
		long htoffset = (long) archiveheader.getHashTablePosition() & 0xFFFFFFFFL;
		int htsize = archiveheader.getHashTableSize();
		int rsize = htsize * mpq.data.HashTableEntry.STRUCT_SIZE;
		// version 2
		if( version >= 1 ){
			htoffset|= ((long) archiveheader.getHashTablePositionHigh() & 0xFFFFL) << 32;
		}
		// version 3
		int csize;
		if( version >= 3 ){
			csize = (int) archiveheader.getHashTableSizeCompressed();
		}else{
			csize = rsize;
		}
		
		// 校验哈希表
		// 没有要加载的哈希表
		if( htoffset == 0 ){
			hashTable = null;
			return;
		// 哈希表大小不是 2 的幂
		}else if( (htsize & htsize - 1) != 0 )
			throw new MPQException("hashtable was not power of two ( was " + htsize + " )");
		
		// 读取 MPQ 归档哈希表
		ByteBuffer buffer = ByteBuffer.allocate(rsize);
		buffer.limit(csize);
		in.position(htoffset + archiveOffset);
		while( buffer.hasRemaining() )
			if( in.read(buffer) == -1 )
				break;
		buffer.rewind();
		
		// 解密哈希表
		Cryption.decryptData(buffer, buffer, Cryption.KEY_HASH_TABLE);
		
		// 解压哈希表
		if( csize < rsize ){
			buffer = new Compression().blockDecompressAny(buffer, ByteBuffer.allocate(rsize));
			if( buffer.limit() != buffer.capacity() ) LOGGER.error("hashtable decompressed size did not match expected size");
		}
		
		// 反序列化哈希表
		HashTableEntry[] entries = new HashTableEntry[htsize];
		mpq.data.HashTableEntry htentry = new mpq.data.HashTableEntry();
		for( int i = 0 ; i < htsize ; i+= 1 ){
			htentry.move(buffer);
			HashTableEntry tempentry = new HashTableEntry();
			tempentry.hash = htentry.getHash();
			tempentry.locale = htentry.getLocale();
			tempentry.platform = htentry.getPlatform();
			tempentry.blockIndex = htentry.getBlockIndex();
			entries[i] = tempentry;
			buffer.position(buffer.position() + mpq.data.HashTableEntry.STRUCT_SIZE);
		}
		hashTable = new HashTable(entries);
	}
	
	private void deserializeBlockTable(SeekableByteChannel in, ArchiveHeader archiveheader) throws IOException, MPQException{
		// 反序列化头部
		// version 1
		long btoffset = (long) archiveheader.getBlockTablePosition() & 0xFFFFFFFFL;
		int btsize = archiveheader.getBlockTableSize();
		int rsize = btsize * mpq.data.BlockTableEntry.STRUCT_SIZE;
		// version 2
		long hbtoffset;
		int rhsize;
		if( version >= 1 ){
			hbtoffset = archiveheader.getHighBlockTablePosition();
			rhsize = btsize * 2;
			btoffset|= ((long) archiveheader.getBlockTablePositionHigh() & 0xFFFFL) << 32;
		}else{
			hbtoffset = 0;
			rhsize = 0;
		}
		// version 4
		int csize;
		int chsize;
		if( version >= 3 ){
			csize = (int) archiveheader.getBlockTableSizeCompressed();
			chsize = (int) archiveheader.getHighBlockTableSizeCompressed();
		}else{
			csize = rsize;
			chsize = rhsize;
		}
		
		// 校验块表
		// 没有要加载的块表
		if( btoffset == 0 ){
			blockTable = null;
			return;
		// 块表大小钳制
		}else if( btsize > 1 << 20 || btsize < 0 ){
			LOGGER.error("blocktable is stupidly large ( " + btsize + " ) so was clamped to " + (1 << 20));
			btsize = 1 << 20;
		}
		
		// 读取 MPQ 归档块表
		ByteBuffer buffer = ByteBuffer.allocate(rsize);
		buffer.limit(csize);
		in.position(btoffset + archiveOffset);
		while( buffer.hasRemaining() )
			if( in.read(buffer) == -1 )
				break;
		buffer.rewind();
		
		// 解密块表
		Cryption.decryptData(buffer, buffer, Cryption.KEY_BLOCK_TABLE);
		
		// 解压块表
		if( csize < rsize ){
			buffer = new Compression().blockDecompressAny(buffer, ByteBuffer.allocate(rsize));
			if( buffer.limit() != buffer.capacity() ) LOGGER.error("blocktable decompressed size did not match expected size");
		}
		
		// 反序列化块表
		BlockTableEntry[] entries = new BlockTableEntry[btsize];
		mpq.data.BlockTableEntry btentry = new mpq.data.BlockTableEntry();
		for( int i = 0 ; i < btsize ; i+= 1 ){
			btentry.move(buffer);
			BlockTableEntry tempentry = new BlockTableEntry();
			tempentry.filePosition = (long) btentry.getFilePosition() & 0xFFFFFFFFL;
			tempentry.compressedSize = btentry.getCompressedSize();
			tempentry.fileSize = btentry.getFileSize();
			tempentry.flags = btentry.getFlags();
			entries[i] = tempentry;
			buffer.position(buffer.position() + mpq.data.BlockTableEntry.STRUCT_SIZE);
		}
		
		// 加入高位块表
		if( hbtoffset > 0 ){
			// 读取 MPQ 归档高位块表
			buffer = ByteBuffer.allocate(rhsize);
			buffer.limit(chsize);
			in.position(hbtoffset + archiveOffset);
			while( buffer.hasRemaining() )
				if( in.read(buffer) == -1 )
					break;
			buffer.rewind();
			
			// 解压高位块表
			if( chsize < rhsize ){
				buffer = new Compression().blockDecompressAny(buffer, ByteBuffer.allocate(rhsize));
				if( buffer.limit() != buffer.capacity() ) LOGGER.error("high blocktable decompressed size did not match expected size");
			}
			
			// 反序列化高位块表
			short[] highposarray = RawArrays.getShortArray(buffer);
			for( int i = 0 ; i < btsize ; i+= 1 ){
				entries[i].filePosition|= ((long) highposarray[i] & 0xFFFFL) << 32;
			}
		}
		blockTable = new BlockTable(entries);
	}
	
	public void loadArchive(SeekableByteChannel in, boolean fold) throws IOException, MPQException{
		// 查找归档头
		ArchiveHeader archiveheader = locateArchive(in);
		
		// 反序列化归档全局量
		archiveSize = (long) archiveheader.getArchiveSize() & 0xFFFFFFFFL;
		// force old allows support for Warcraft III archives with corrupted version field (not 0)
		if( fold ) version = 0;
		else version = archiveheader.getFormatVersion();
		blockShift = archiveheader.getBlockSize();
		if( version >= 2 ) archiveSize = archiveheader.getArchiveSizeLong();
		
		// 反序列化归档各组件
		deserializeHashTable(in, archiveheader);
		deserializeBlockTable(in, archiveheader);
		if( version >= 2 ) LOGGER.error("het and bet tables not supported");
	}
	
	public MPQArchive(SeekableByteChannel in) throws MPQException, IOException{
		loadArchive(in, false);
	}
	
	public MPQArchive(){
	}
	
	public long getArchiveOffset() {
		return archiveOffset;
	}

	public short getBlockShift() {
		return blockShift;
	}

	public short getVersion() {
		return version;
	}

	public boolean isOffsetInArchive(long offset){
		return offset >= 0 && offset <= archiveSize;
	}
	
	public boolean isPositionInArchive(long position){
		return isOffsetInArchive(position - archiveOffset);
	}
	
	public int lookupPath(String path) throws MPQException{
		return hashTable.lookupBlock(new HashLookup(path));
	}
	
	public BlockTableEntry lookupHash(HashLookup hash) throws MPQException{
		return blockTable.lookupEntry(hashTable.lookupBlock(hash));
	}
	
	public ArchivedFile lookupHash2(HashLookup hash) throws MPQException{
		return new ArchivedFile(this, hash, blockTable.lookupEntry(hashTable.lookupBlock(hash)));
	}
}
