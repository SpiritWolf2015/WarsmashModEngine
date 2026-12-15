package net.warsmash.map;
// 职责：地图下载器的序列号诊断、文件写入与 CRC32C 校验测试。

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.CRC32C;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class NetMapDownloaderTest {

	private static long expectedChecksum(final byte[] data) {
		final CRC32C checksum = new CRC32C();
		checksum.update(data);
		return checksum.getValue();
	}

	@Test
	public void inSequenceChunksAreWrittenInOrderAndChecksummed(@TempDir final Path tempDir) throws Exception {
		final Path file = tempDir.resolve("nested/map.w3x");
		final NetMapDownloader downloader = new NetMapDownloader(file.toFile());
		final byte[] first = new byte[] { 1, 2, 3 };
		final byte[] second = new byte[] { 4, 5 };
		final byte[] all = new byte[] { 1, 2, 3, 4, 5 };
		downloader.receive(0, ByteBuffer.wrap(first));
		downloader.receive(1, ByteBuffer.wrap(second));
		assertEquals(expectedChecksum(all), downloader.finish(2));
		assertArrayEquals(all, Files.readAllBytes(file));
		assertTrue(downloader.isSequenceNumberingOK());
	}

	@Test
	public void outOfSequenceReceiveAndFinishAreDiagnosedButStillChecksummed(
			@TempDir final Path tempDir) throws Exception {
		final Path file = tempDir.resolve("map.w3x");
		final NetMapDownloader downloader = new NetMapDownloader(file.toFile());
		downloader.receive(0, ByteBuffer.wrap(new byte[] { 7 }));
		downloader.receive(2, ByteBuffer.wrap(new byte[] { 8, 9 }));
		assertFalse(downloader.isSequenceNumberingOK());
		assertEquals(expectedChecksum(new byte[] { 7, 8, 9 }), downloader.finish(4));
		assertFalse(downloader.isSequenceNumberingOK());
		assertArrayEquals(new byte[] { 7, 8, 9 }, Files.readAllBytes(file));
	}

	@Test
	public void emptyDownloadHasZeroChecksumAndNoSequenceError(@TempDir final Path tempDir) throws Exception {
		final Path file = tempDir.resolve("map.w3x");
		final NetMapDownloader downloader = new NetMapDownloader(file.toFile());
		assertEquals(expectedChecksum(new byte[0]), downloader.finish(0));
		assertTrue(downloader.isSequenceNumberingOK());
		assertArrayEquals(new byte[0], Files.readAllBytes(file));
	}
}
