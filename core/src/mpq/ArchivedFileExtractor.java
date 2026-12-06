package mpq;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;

import mpq.compression.Compression;
import mpq.util.Cryption;

public class ArchivedFileExtractor {
	private static final Logger LOGGER = LogManager.getLogger(ArchivedFileExtractor.class);

	private Compression decompress = new Compression();
	
	public ByteBuffer readBlock(ByteBuffer bufferold, SeekableByteChannel in, ArchivedFile file, int block) throws IOException, MPQException{
		// 计算当前块大小
		int currentSize;
		if( file.fileSize < (block + 1) * bufferold.capacity() )
			currentSize = file.fileSize % bufferold.capacity();
		else
			currentSize = bufferold.capacity();
		
		// 读取块
		if( file.blockOffsets != null ){
			// 使用块偏移表
			if( !file.ready ){
				file.loadOffsets(in);
			}
			bufferold.limit(file.blockOffsets[block+1] - file.blockOffsets[block]);
			in.position(file.fileOffset + file.blockOffsets[block]);
		}else{
			// 计算偏移量
			bufferold.limit(currentSize);
			in.position(file.fileOffset + bufferold.capacity() * block);
		}
		while( bufferold.hasRemaining() )
			if( in.read(bufferold) == -1 )
				break;
		bufferold.rewind();
		
		// 需要时解密
		if( file.key != 0 ){
			Cryption.decryptData(bufferold, bufferold, file.key + block);
		}
		
		// CRC 校验在此处进行
		if( file.blockChecksums != null ){
			// 待办：补充 CRC 支持
			LOGGER.error("block sector CRC validation currently not supported");
		}
				
		// 需要时解压
		if( file.compression > 0 ){
			// 仅在块被压缩时解压
			if( bufferold.limit() < currentSize ){				
				// 解压块
				if( file.compression >= 3 ){
					bufferold = decompress.blockDecompress3(bufferold, file.blockShift);
				}else if( file.compression == 2 ){
					bufferold = decompress.blockDecompress2(bufferold, file.blockShift);
				}else{
					bufferold = decompress.blockDecompress1(bufferold, file.blockShift);
				}
			}
		}
		return bufferold;
	}
}
