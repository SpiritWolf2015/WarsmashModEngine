package com.hiveworkshop.blizzard.casc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import com.hiveworkshop.blizzard.casc.nio.MalformedCASCStructureException;

import org.junit.jupiter.api.Test;

/** 职责：用内存字节缓冲验证 CASC 配置文件的键值解码、注释、去重与英文失败原因。 */
public class ConfigurationFileContractTest {

	private static ByteBuffer buffer(final String text) {
		return ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
	}

	private static ConfigurationFile parse(final String text) throws Exception {
		return new ConfigurationFile(buffer(text));
	}

	@Test
	public void constantsKeepDeclaredLayout() {
		assertEquals("config", ConfigurationFile.CONFIGURATION_FOLDER_NAME);
		assertEquals(2, ConfigurationFile.BUCKET_NAME_LENGTH);
		assertEquals(2, ConfigurationFile.BUCKET_TIERS);
		assertEquals("UTF-8", ConfigurationFile.FILE_ENCODING.name());
	}

	@Test
	public void plainAssignmentsAreTrimmedAndExposed() throws Exception {
		final ConfigurationFile file = parse("  first = alpha  \nsecond=beta\n");
		assertEquals(2, file.getConfiguration().size());
		assertEquals("alpha", file.getConfiguration().get("first"));
		assertEquals("beta", file.getConfiguration().get("second"));
		assertSame(file.getConfiguration(), file.getConfiguration());
		assertNull(file.getConfiguration().get("missing"));
	}

	@Test
	public void commentsAndBlankLinesAreIgnored() throws Exception {
		final ConfigurationFile file = parse("# whole line comment\n\n  # indented comment\n"
				+ "key = value # trailing comment\nother=two\n");
		assertEquals(2, file.getConfiguration().size());
		assertEquals("value", file.getConfiguration().get("key"));
		assertEquals("two", file.getConfiguration().get("other"));
		assertTrue(parse("   \n#only\n").getConfiguration().isEmpty());
	}

	@Test
	public void recordWithoutAssignmentIsRejected() throws Exception {
		try {
			parse("key = value\nmalformed\n");
			fail("Expected a record without assignment to be rejected");
		}
		catch (final MalformedCASCStructureException exception) {
			assertEquals("configuration file line contains record with no assignment", exception.getMessage());
		}
	}

	@Test
	public void duplicateKeysAreRejected() throws Exception {
		try {
			parse("key=one\nkey=two\n");
			fail("Expected a duplicate key to be rejected");
		}
		catch (final MalformedCASCStructureException exception) {
			assertEquals("configuration file contains duplicate key declarations", exception.getMessage());
		}
	}

	@Test
	public void inlineCommentCanProduceAnEmptyRecord() throws Exception {
		final ConfigurationFile file = parse("  # comment only with padding\nkey=value#tail\n");
		assertEquals(1, file.getConfiguration().size());
		assertEquals("value", file.getConfiguration().get("key"));
	}
}
