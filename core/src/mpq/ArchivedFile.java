package mpq;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;
import java.io.Serializable;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;

import mpq.data.RawArrays;
import mpq.util.Cryption;

public class ArchivedFile implements Serializable {
	private static final Logger LOGGER = LogManager.getLogger(ArchivedFile.class);

	private static final long serialVersionUID = 5033693351138253083L;
	
	// CRC 是 Adler 吗？
	// CRC 需要版本安全检查。
	// 规范未说明 CRC 块大小大于归档块大小的情形，假定它永不发生，可能需要作为特例处理。
	// Specification is unclear when [(file is single unit) equals TRUE AND (file uses CRC) equals TRUE]. Assuming flag is ignored.
	// 单单元文件需要版本安全检查。
	
	public boolean ready;
	public final int blockShift;
	public final int compressedSize;
	public final int fileSize;
	public final int flags;
	public final long fileOffset;
	public final int[] blockOffsets;
	public int[] blockChecksums = null;
	public final int key;
	public final byte compression;
	
	public ArchivedFile( MPQArchive archive, HashLookup search, BlockTableEntry file ) throws MPQException{
		// 加载简单值
		compressedSize = file.compressedSize;
		fileSize = file.fileSize;
		flags = file.flags;
		fileOffset = file.filePosition + archive.getArchiveOffset();
		
		// 加载复杂值
		if( hasFlag(BlockTable.FLAG_SINGLE_UNIT) ) blockShift = -fileSize;
		else blockShift = archive.getBlockShift();
		
		if( hasFlag(BlockTable.FLAG_ENCRYPTED) ){
			int key = Cryption.HashString(search.lookup, Cryption.MPQ_HASH_FILE_KEY);
			if( hasFlag(BlockTable.FLAG_FIX_KEY) ){
				key = Cryption.adjustFileDecryptKey(key, file.getFilePosition(), file.getFileSize());
			}
			this.key = key;
		}else
			key = 0;
		
		if( hasFlag(BlockTable.FLAG_COMPRESS | BlockTable.FLAG_IMPLODE) ){
			// 块不能同时被压缩和 implode
			if( hasFlag(BlockTable.FLAG_COMPRESS) && hasFlag(BlockTable.FLAG_IMPLODE) ) throw new MPQException("invalid block: a block is both compressed and imploded");
			
			// 确定要使用的扇区压缩类型
			if( hasFlag(BlockTable.FLAG_COMPRESS) ){
				if( archive.getVersion() > 1 ) compression = 3;
				else compression = 2;
			}else{
				compression = 1;
			}
			
			// 为统一处理，所有压缩文件都使用扇区表
			// 单单元文件有已知的扇区表
			if( hasFlag(BlockTable.FLAG_SINGLE_UNIT) ){
				
				blockOffsets = new int[2];
				blockOffsets[1] = compressedSize;
				blockChecksums = null;
				ready = true;
			// 扇区表需要查找
			}else{
				int blockn = (fileSize + (512 << blockShift) - 1) / (512 << blockShift);
				
				// 若使用 CRC，会有一个额外的校验扇区，含其它所有扇区的校验和。
				if( hasFlag(BlockTable.FLAG_SECTOR_CRC) ) blockn+= 1;
				
				blockOffsets = new int[blockn+1];
				ready = false;
			}
		}else{
			compression = 0;
			blockOffsets = null;
			ready = true;
		}
	}
	
	public void loadOffsets( SeekableByteChannel in ) throws IOException, MPQException{
		// 从文件读取扇区表
		ByteBuffer temp = ByteBuffer.allocate(blockOffsets.length * 4);
		in.position( fileOffset );
		while( temp.hasRemaining() )
			if( in.read(temp) == -1 )
				break;
		temp.rewind();
		
		// 需要时解密
		if( hasFlag(BlockTable.FLAG_ENCRYPTED) ){
			Cryption.decryptData(temp, temp, key - 1);
		}
		
		// 解析扇区表
		RawArrays.getArray(temp, blockOffsets);
		
		// 校验偏移量以防数据损坏
		if( blockOffsets[0] >= 0 && blockOffsets[0] < blockOffsets.length * 4 ||
				blockOffsets[0] < 0 && blockOffsets[blockOffsets.length - 1] > 0 ) throw new MPQException("block sector intersects sector offset table");
		else if( blockOffsets[0] < 0 || blockOffsets[0] > blockOffsets.length * 4 ) 
			LOGGER.error(String.format("block at %X has detached sectors starting at %X (%d bytes from end of sector table)%n",
					fileOffset, fileOffset + blockOffsets[0], blockOffsets[0] - blockOffsets.length * 4));
		if( fileOffset + blockOffsets[0] < 0 || fileOffset + blockOffsets[blockOffsets.length - 1] > in.size() )
			throw new MPQException("block sector located outside channel");
		for( int i = 1, prevoff = blockOffsets[0] ; i < blockOffsets.length ; i+= 1){
			int curroff = blockOffsets[i];
			if( curroff < prevoff ) throw new MPQException("block sector with negative size");
			prevoff = curroff;
		}
		
		// 若存在 CRC 扇区则加载
		if( hasFlag(BlockTable.FLAG_SECTOR_CRC) && blockOffsets[blockOffsets.length - 1] != blockOffsets[blockOffsets.length - 2] ){
			LOGGER.error("block sector CRC reading currently not supported");
		}
		
		ready = true;
	}
	
	public boolean hasFlag(int flag){
		return (flags & flag) != 0;
	}
}


