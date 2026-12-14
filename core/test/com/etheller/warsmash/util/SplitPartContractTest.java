package com.etheller.warsmash.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/** 职责：回归验证全仓机械拆分部件的字段回传契约与 run() 局部遮蔽。 */
public class SplitPartContractTest {
	private static final Pattern FIELD = Pattern.compile("public\\s+(?:final\\s+)?[\\w<>\\[\\], .?]+?\\s+(\\w+)\\s*;");
	private static final Pattern CONSTRUCTOR = Pattern.compile("public\\s+\\w+\\(([^)]*)\\)\\s*\\{");
	private static final Pattern SELF_ASSIGN = Pattern.compile("\\bthis\\.(\\w+)\\s*=\\s*(\\w+)\\s*;");
	private static final Pattern LOCAL_DECL = Pattern
			.compile("(?m)^[ \\t]*(?:final\\s+)?[A-Za-z_][\\w<>\\[\\], .?]*\\s+(\\w+)\\s*=\\s*[^;]+;");
	private static final Pattern RUN = Pattern.compile("public\\s+\\w+\\s+run\\s*\\([^)]*\\)\\s*\\{");
	private static final Pattern PART_BINDING = Pattern
			.compile("(\\w+)\\s*=\\s*new\\s+(?:[\\w.]+\\.)?(\\w*Part\\w*)\\s*\\(");
	private static final Pattern INSTANCE_ASSIGN = Pattern.compile("\\b(\\w+)\\s*\\.\\s*(\\w+)\\s*=(?!=)");

	@Test
	public void allPartsHonorFieldContract() throws Exception {
		final List<Path> sources = new ArrayList<>();
		collect(Path.of("src"), sources, false);
		assertTrue(sources.size() > 100);
		System.out.println("SplitPartContractTest: scanned " + sources.size() + " part classes");
		final Map<String, Set<String>> callerAssignments = callerAssignments();
		final List<String> violations = new ArrayList<>();
		for (final Path source : sources) {
			violations.addAll(inspect(source, callerAssignments));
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

	@Test
	public void repairedPartsExposeTheirContextFields() throws Exception {
		final String fdfPackage = "com.etheller.warsmash.parsers.fdf.";
		final String uiPackage = "com.etheller.warsmash.viewer5.handlers.w3x.ui.";
		final String simulationPackage = "com.etheller.warsmash.viewer5.handlers.w3x.simulation.";
		final Class<?> inflatePart3 = Class.forName(fdfPackage + "GameUIInflatePart3");
		assertNotNull(inflatePart3.getDeclaredField("viewport2"));
		assertNotNull(inflatePart3.getDeclaredField("inflatedFrame"));
		assertEquals(4, inflatePart3.getConstructors()[0].getParameterCount());
		final Class<?> inflatePart5 = Class.forName(fdfPackage + "GameUIInflatePart5");
		assertNotNull(inflatePart5.getDeclaredField("inDecorateFileNames"));
		assertEquals(6, inflatePart5.getConstructors()[0].getParameterCount());
		final Class<?> inflatePart6 = Class.forName(fdfPackage + "GameUIInflatePart6");
		assertNotNull(inflatePart6.getDeclaredField("viewport2"));
		assertEquals(6, inflatePart6.getConstructors()[0].getParameterCount());
		final Class<?> meleeUpdatePart1 = Class.forName(uiPackage + "MeleeUIUpdatePart1");
		assertNotNull(meleeUpdatePart1.getDeclaredField("up"));
		assertNotNull(meleeUpdatePart1.getDeclaredField("down"));
		assertNotNull(meleeUpdatePart1.getDeclaredField("left"));
		assertNotNull(meleeUpdatePart1.getDeclaredField("right"));
		assertNotNull(meleeUpdatePart1.getDeclaredField("baseMouseX"));
		assertNotNull(meleeUpdatePart1.getDeclaredField("baseMouseY"));
		assertNotNull(meleeUpdatePart1.getDeclaredField("WORLD_FRAME_MESSAGE_FADE_DURATION"));
		assertNotNull(meleeUpdatePart1.getDeclaredField("BUILDING_PATHING_PREVIEW_KEY"));
		assertEquals(5, meleeUpdatePart1.getConstructors()[0].getParameterCount());
		final Class<?> computeStatePart1 = Class.forName(simulationPackage + "CUnitComputeUnitStatePart1");
		assertNotNull(computeStatePart1.getDeclaredField("game"));
		assertEquals(3, computeStatePart1.getConstructors()[0].getParameterCount());
	}

	/** 扫描调用方源码，按 new <Part>(...) 的实例变量归集显式补偿字段。 */
	private Map<String, Set<String>> callerAssignments() throws IOException {
		final List<Path> sources = new ArrayList<>();
		collect(Path.of("src"), sources, true);
		final Map<String, Set<String>> result = new HashMap<>();
		for (final Path source : sources) {
			final String text = Files.readString(source);
			final Map<String, String> bindings = new HashMap<>();
			final Matcher bindingMatcher = PART_BINDING.matcher(text);
			while (bindingMatcher.find()) {
				bindings.put(bindingMatcher.group(1), bindingMatcher.group(2));
			}
			if (bindings.isEmpty()) {
				continue;
			}
			final Matcher assignMatcher = INSTANCE_ASSIGN.matcher(text);
			while (assignMatcher.find()) {
				final String className = bindings.get(assignMatcher.group(1));
				if (className != null) {
					Set<String> fields = result.get(className);
					if (fields == null) {
						fields = new HashSet<>();
						result.put(className, fields);
					}
					fields.add(assignMatcher.group(2));
				}
			}
		}
		return result;
	}

	private List<String> inspect(final Path source, final Map<String, Set<String>> callerAssignments) throws IOException {
		final String text = Files.readString(source);
		final List<String> out = new ArrayList<>();
		final List<String> fields = new ArrayList<>();
		final Matcher fieldMatcher = FIELD.matcher(text);
		while (fieldMatcher.find()) {
			fields.add(fieldMatcher.group(1));
		}
		final Matcher runMatcher = RUN.matcher(text);
		String runBody = "";
		if (runMatcher.find()) {
			runBody = text.substring(runMatcher.end(), Math.min(text.length(), runMatcher.end() + 40000));
		}
		final String className = source.getFileName().toString().replace(".java", "");
		Set<String> compensatedByCaller = callerAssignments.get(className);
		if (compensatedByCaller == null) {
			compensatedByCaller = new HashSet<>();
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
				final String field = assignMatcher.group(1);
				if (field.equals(assignMatcher.group(2)) && !params.contains(assignMatcher.group(2))
						&& !compensatedByCaller.contains(field) && !assignedInRun(runBody, field)) {
					out.add(source.getFileName() + ": uncompensated self-assigned field " + field);
				}
			}
		}
		final Matcher localMatcher = LOCAL_DECL.matcher(runBody);
		while (localMatcher.find()) {
			if (fields.contains(localMatcher.group(1))) {
				out.add(source.getFileName() + ": shadowed field " + localMatcher.group(1));
				break;
			}
		}
		return out;
	}

	/** run() 体内出现字段赋值即视为已补偿，不区分是否带 this. 前缀。 */
	private boolean assignedInRun(final String runBody, final String field) {
		return Pattern.compile("(?:this\\.)?\\b" + Pattern.quote(field) + "\\s*=(?!=)").matcher(runBody).find();
	}

	private void collect(final Path dir, final List<Path> out, final boolean allJava) throws IOException {
		try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
			for (final Path entry : stream) {
				if (Files.isDirectory(entry)) {
					collect(entry, out, allJava);
				} else {
					final String name = entry.getFileName().toString();
					if (name.endsWith(".java") && (allJava || name.contains("Part"))) {
						out.add(entry);
					}
				}
			}
		}
	}
}
