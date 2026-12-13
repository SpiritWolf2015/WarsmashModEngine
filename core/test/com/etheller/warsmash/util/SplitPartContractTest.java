package com.etheller.warsmash.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/** 职责：回归验证机械拆分部件不存在构造自赋值与 run() 局部遮蔽字段。 */
public class SplitPartContractTest {
	private static final Pattern FIELD = Pattern.compile("public\\s+(?:final\\s+)?[\\w<>\\[\\], .?]+?\\s+(\\w+)\\s*;");
	private static final Pattern CONSTRUCTOR = Pattern.compile("public\\s+\\w+\\(([^)]*)\\)\\s*\\{");
	private static final Pattern SELF_ASSIGN = Pattern.compile("\\bthis\\.(\\w+)\\s*=\\s*(\\w+)\\s*;");
	private static final Pattern LOCAL_DECL = Pattern.compile("\\b(?:final\\s+)?[\\w<>\\[\\], .?]+?\\s+(\\w+)\\s*=\\s*[^;]+;");
	private static final String CRITICAL_PART_NAMES = "CUnitSetBuildQueueItemPart2.java,CUnitSetBuildQueueItemPart4.java"
			+ ",CUnitGetBuildQueueTimeRemainingPart3.java,MeleeUICreateScriptDialogPart2.java"
			+ ",RenderUnitUpdateAnimationsPart1.java,CUnitOrderPart2.java"
			+ ",CUnitDamagePart1.java,CUnitRemovePart1.java,CUnitSetYPart1.java"
			+ ",CUnitBackToWorkPart3.java";

	@Test
	public void criticalPartsHaveNoFieldShadowing() throws Exception {
		final List<Path> sources = new ArrayList<>();
		collect(Path.of("src"), sources);
		assertTrue(sources.size() > 100);
		final List<String> violations = new ArrayList<>();
		for (final Path source : sources) {
			if (!isCritical(source)) {
				continue;
			}
			violations.addAll(inspect(source));
		}
		assertEquals(List.of(), violations);
	}

	@Test
	public void animationPartExposesFrameParameters() throws Exception {
		final String name = "com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnitUpdateAnimationsPart1";
		final Class<?> type = Class.forName(name);
		assertNotNull(type.getDeclaredField("deltaTime"));
		assertNotNull(type.getDeclaredField("dx"));
		assertNotNull(type.getDeclaredField("dy"));
		assertNotNull(type.getDeclaredField("movementType"));
		assertNotNull(type.getDeclaredField("currentWalkableUnder"));
		assertNotNull(type.getDeclaredField("standingOnWater"));
	}

	@Test
	public void trainingQueuePartTakesSimulationAndQueueType() throws Exception {
		final String name = "com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnitSetBuildQueueItemPart2";
		final Class<?> type = Class.forName(name);
		assertEquals(4, type.getConstructors()[0].getParameterCount());
	}

	private boolean isCritical(final Path source) {
		for (final String name : CRITICAL_PART_NAMES.split(",")) {
			if (source.getFileName().toString().equals(name)) {
				return true;
			}
		}
		return false;
	}

	private List<String> inspect(final Path source) throws IOException {
		final String text = Files.readString(source);
		final List<String> out = new ArrayList<>();
		final List<String> fields = new ArrayList<>();
		final Matcher fieldMatcher = FIELD.matcher(text);
		while (fieldMatcher.find()) {
			fields.add(fieldMatcher.group(1));
		}
		final Matcher ctorMatcher = CONSTRUCTOR.matcher(text);
		while (ctorMatcher.find()) {
			final List<String> params = new ArrayList<>();
			for (final String part : ctorMatcher.group(1).split(",")) {
				final String[] words = part.trim().split("\\s+");
				if (words.length > 1) {
					params.add(words[words.length - 1]);
				}
			}
			final String body = text.substring(ctorMatcher.end(), Math.min(text.length(), ctorMatcher.end() + 700));
			final Matcher assignMatcher = SELF_ASSIGN.matcher(body);
			while (assignMatcher.find()) {
				if (assignMatcher.group(1).equals(assignMatcher.group(2))
						&& !params.contains(assignMatcher.group(2))) {
					out.add(source.getFileName() + ": self-assigned field " + assignMatcher.group(1));
				}
			}
		}
		final Matcher runMatcher = Pattern.compile("public\\s+\\w+\\s+run\\s*\\([^)]*\\)\\s*\\{").matcher(text);
		if (runMatcher.find()) {
			final String body = text.substring(runMatcher.end(), Math.min(text.length(), runMatcher.end() + 40000));
			final Matcher localMatcher = LOCAL_DECL.matcher(body);
			while (localMatcher.find()) {
				if (fields.contains(localMatcher.group(1))) {
					out.add(source.getFileName() + ": shadowed field " + localMatcher.group(1));
					break;
				}
			}
		}
		return out;
	}

	private void collect(final Path dir, final List<Path> out) throws IOException {
		try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
			for (final Path entry : stream) {
				if (Files.isDirectory(entry)) {
					collect(entry, out);
				} else if (entry.getFileName().toString().endsWith(".java")
						&& entry.getFileName().toString().contains("Part")) {
					out.add(entry);
				}
			}
		}
	}
}
