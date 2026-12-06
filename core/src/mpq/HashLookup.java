package mpq;

import java.io.Serializable;

import mpq.util.Cryption;

public class HashLookup implements Serializable {
	private static final long serialVersionUID = -731458056988218435L;
	
	public final byte[] lookup;
	public final long hash;
	public final int index;
	
	public HashLookup(String path){
		// 把字符串转换为 8 位 ascii
		byte[] raw = Cryption.stringToHashable(path);
		
		// 生成哈希表查找参数
		hash = Cryption.HashString(raw, Cryption.MPQ_HASH_NAME_A) & 0xFFFFFFFFL | (long)Cryption.HashString(raw, Cryption.MPQ_HASH_NAME_B)<<32;
		index = Cryption.HashString(raw, Cryption.MPQ_HASH_TABLE_OFFSET);
		
		// 查找文件名
		int index = 0;
		for( int i = raw.length ; --i >= 0 ; ){
			if( raw[i] == (byte) '\\' || raw[i] == (byte) '/' ){
				index = i + 1;
				break;
			}
		}
		
		// 保存原始 ascii 文件名，以防文件被加密
		lookup = new byte[raw.length - index];
		System.arraycopy(raw, index, lookup, 0, lookup.length);		
	}
}
