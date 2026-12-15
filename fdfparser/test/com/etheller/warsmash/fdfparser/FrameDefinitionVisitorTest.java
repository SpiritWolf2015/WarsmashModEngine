package com.etheller.warsmash.fdfparser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.etheller.warsmash.parsers.fdf.datamodel.FrameClass;
import com.etheller.warsmash.parsers.fdf.datamodel.FrameDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FrameTemplateEnvironment;
import org.junit.jupiter.api.Test;

/** 职责：验证 FrameDefinitionVisitor 对各类 FDF 语句的内存解析与模板环境写入语义。 */
public class FrameDefinitionVisitorTest {

	@Test
	public void stringListStatementAddsDecoratedStrings() {
		final FrameTemplateEnvironment templates = new FrameTemplateEnvironment();
		final String text = "StringList { Key \"Value\", Other \"Text\", }";
		final FrameDefinition result = FdfTestSupport.parse(text, templates, new InMemoryFDFParserBuilder());
		assertNull(result);
		assertEquals("Value", templates.getDecoratedString("Key"));
		assertEquals("Text", templates.getDecoratedString("Other"));
		assertEquals("Missing", templates.getDecoratedString("Missing"));
	}

	@Test
	public void frameDefinitionStoresTemplateAndFields() {
		final FrameTemplateEnvironment templates = new FrameTemplateEnvironment();
		final String text = "Frame \"BACKDROP\" \"Parent\" { Width 0.5, }";
		final FrameDefinition result = FdfTestSupport.parse(text, templates, new InMemoryFDFParserBuilder());
		assertNotNull(result);
		assertEquals("Parent", result.getName());
		assertEquals("BACKDROP", result.getFrameType());
		assertEquals(FrameClass.Frame, result.getFrameClass());
		assertEquals(0.5f, result.getFloat("Width"), 0f);
		assertNull(result.getString("Missing"));
		assertEquals(result, templates.getFrame("Parent"));
	}

	@Test
	public void frameSubTypeInheritsFieldsWithoutChildren() {
		final FrameTemplateEnvironment templates = new FrameTemplateEnvironment();
		final String text = "Frame \"BACKDROP\" \"Parent\" { Width 0.5, String { DecorateFileNames, } }\n"
				+ "Frame \"GLUEBUTTON\" \"Child\" INHERITS \"Parent\" { Height 0.25, }";
		FdfTestSupport.parse(text, templates, new InMemoryFDFParserBuilder());
		final FrameDefinition child = templates.getFrame("Child");
		assertNotNull(child);
		assertEquals("GLUEBUTTON", child.getFrameType());
		assertEquals(0.5f, child.getFloat("Width"), 0f);
		assertEquals(0.25f, child.getFloat("Height"), 0f);
		assertTrue(child.getInnerFrames().isEmpty());
	}

	@Test
	public void frameSubTypeWithChildrenInheritsInnerFrames() {
		final FrameTemplateEnvironment templates = new FrameTemplateEnvironment();
		final String text = "Frame \"BACKDROP\" \"Parent\" { Width 0.5, String { DecorateFileNames, } }\n"
				+ "Frame \"GLUEBUTTON\" \"Child\" INHERITS WITHCHILDREN \"Parent\" { Height 0.25, }";
		FdfTestSupport.parse(text, templates, new InMemoryFDFParserBuilder());
		final FrameDefinition child = templates.getFrame("Child");
		assertNotNull(child);
		assertEquals(0.5f, child.getFloat("Width"), 0f);
		assertEquals(1, child.getInnerFrames().size());
		assertTrue(child.getInnerFrames().get(0).has("DecorateFileNames"));
	}

	@Test
	public void missingParentThrowsWithDiagnostic() {
		final FrameTemplateEnvironment templates = new FrameTemplateEnvironment();
		final String text = "Frame \"GLUEBUTTON\" \"Child\" INHERITS \"Missing\" { }";
		try {
			FdfTestSupport.parse(text, templates, new InMemoryFDFParserBuilder());
			fail("expected IllegalStateException for missing parent");
		}
		catch (final IllegalStateException exc) {
			assertTrue(exc.getMessage().contains("cannot inherit"));
			assertTrue(exc.getMessage().contains("Missing"));
		}
	}

	/** 断言缺父模板的语句被拒绝并给出诊断。 */
	private void assertMissingParentRejected(final String text) {
		final FrameTemplateEnvironment templates = new FrameTemplateEnvironment();
		try {
			FdfTestSupport.parse(text, templates, new InMemoryFDFParserBuilder());
			fail("expected IllegalStateException for missing parent");
		}
		catch (final IllegalStateException exc) {
			assertTrue(exc.getMessage().contains("cannot inherit"));
		}
	}

	@Test
	public void missingParentIsRejectedForEveryInheritsForm() {
		assertMissingParentRejected("Frame \"GLUEBUTTON\" \"Child\" INHERITS WITHCHILDREN \"Missing\" { }");
		assertMissingParentRejected("String INHERITS \"Missing\" { }");
		assertMissingParentRejected("String INHERITS WITHCHILDREN \"Missing\" { }");
		assertMissingParentRejected("String \"Comp\" INHERITS \"Missing\" { }");
		assertMissingParentRejected("String \"Comp\" INHERITS WITHCHILDREN \"Missing\" { }");
	}

	@Test
	public void compDefinitionAndSubTypeVariants() {
		final FrameTemplateEnvironment templates = new FrameTemplateEnvironment();
		final String text = "String \"CompA\" { Width 0.1, String { Width 0.15, } }\n"
				+ "Texture \"CompB\" INHERITS \"CompA\" { Width 0.2, }\n"
				+ "Layer \"CompC\" INHERITS WITHCHILDREN \"CompA\" { Width 0.3, }";
		FdfTestSupport.parse(text, templates, new InMemoryFDFParserBuilder());
		final FrameDefinition compA = templates.getFrame("CompA");
		final FrameDefinition compB = templates.getFrame("CompB");
		final FrameDefinition compC = templates.getFrame("CompC");
		assertNotNull(compA);
		assertEquals(FrameClass.String, compA.getFrameClass());
		assertNull(compA.getFrameType());
		assertEquals(0.1f, compA.getFloat("Width"), 0f);
		assertEquals(0.2f, compB.getFloat("Width"), 0f);
		assertTrue(compB.getInnerFrames().isEmpty());
		assertEquals(1, compC.getInnerFrames().size());
		assertEquals(0.3f, compC.getFloat("Width"), 0f);
	}

	@Test
	public void anonymousCompVariantsCreateInnerFrames() {
		final FrameTemplateEnvironment templates = new FrameTemplateEnvironment();
		final String text = "String \"Base\" { Width 0.1, BaseOnly 0.9, }\n"
				+ "Frame \"BACKDROP\" \"Host\" { "
				+ "String { Width 0.2, } "
				+ "Texture INHERITS \"Base\" { Width 0.3, } "
				+ "Layer INHERITS WITHCHILDREN \"Base\" { Width 0.4, } "
				+ "}";
		FdfTestSupport.parse(text, templates, new InMemoryFDFParserBuilder());
		final FrameDefinition host = templates.getFrame("Host");
		assertNotNull(host);
		assertEquals(3, host.getInnerFrames().size());
		assertEquals(FrameClass.String, host.getInnerFrames().get(0).getFrameClass());
		assertEquals(0.2f, host.getInnerFrames().get(0).getFloat("Width"), 0f);
		assertEquals(FrameClass.Texture, host.getInnerFrames().get(1).getFrameClass());
		assertEquals(0.3f, host.getInnerFrames().get(1).getFloat("Width"), 0f);
		assertEquals(0.9f, host.getInnerFrames().get(1).getFloat("BaseOnly"), 0f);
		assertEquals(FrameClass.Layer, host.getInnerFrames().get(2).getFrameClass());
		assertEquals(0.4f, host.getInnerFrames().get(2).getFloat("Width"), 0f);
		assertEquals(0.9f, host.getInnerFrames().get(2).getFloat("BaseOnly"), 0f);
	}

	@Test
	public void includeStatementVisitsIncludedProgram() {
		final InMemoryFDFParserBuilder builder = new InMemoryFDFParserBuilder();
		builder.put("included.fdf", "StringList { Included \"Yes\", }\n"
				+ "Frame \"BACKDROP\" \"FromInclude\" { Width 0.9, }");
		final FrameTemplateEnvironment templates = new FrameTemplateEnvironment();
		final String text = "IncludeFile \"included.fdf\",";
		final FrameDefinition result = FdfTestSupport.parse(text, templates, builder);
		assertNull(result);
		assertEquals("Yes", templates.getDecoratedString("Included"));
		assertNotNull(templates.getFrame("FromInclude"));
		assertEquals(0.9f, templates.getFrame("FromInclude").getFloat("Width"), 0f);
	}

	@Test
	public void emptyProgramLeavesEnvironmentEmpty() {
		final FrameTemplateEnvironment templates = new FrameTemplateEnvironment();
		final FrameDefinition result = FdfTestSupport.parse("\n", templates, new InMemoryFDFParserBuilder());
		assertNull(result);
		assertNull(templates.getFrame("Anything"));
		assertEquals("Anything", templates.getDecoratedString("Anything"));
	}
}
