package com.etheller.interpreter.ast.util;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Melee 初始化链的有界英文诊断：按路径、函数名与对象类别去重，不改变加载行为。 */
public final class InitializationDiagnostics {
	private static final Logger LOGGER = LogManager.getLogger(InitializationDiagnostics.class);
	private static final Set<String> REPORTED_KEYS = new HashSet<>();

	private InitializationDiagnostics() {
	}

	/** 记录数据源实际命中的 JASS 脚本路径，按路径去重。 */
	public static void reportScriptHit(final String path) {
		reportOnce("script:" + path, "JASS script path resolved: " + path);
	}

	/** 记录脚本路径查询未命中，按路径去重。 */
	public static void reportScriptMiss(final String path) {
		reportOnce("miss:" + path, "JASS script path not found: " + path);
	}

	/** 记录初始化线程装配的函数名与声明状态，按函数名去重。 */
	public static void reportThreadAssembly(final String functionName, final boolean declared) {
		reportOnce("thread:" + functionName, "Initialization thread " + functionName + " declared=" + declared);
	}

	/** 记录可选初始化入口缺失，按函数名去重，不中断后续线程装配。 */
	public static void reportMissingThread(final String functionName) {
		if (REPORTED_KEYS.add("missing-thread:" + functionName)) {
			LOGGER.warn("Optional initialization thread not declared: " + functionName);
		}
	}

	/** 记录地图预置对象总数，按类别去重。 */
	public static void reportObjectCount(final String kind, final int count) {
		reportOnce("count:" + kind, "Map " + kind + " count: " + count);
	}

	/** 判断是否为 JASS 脚本路径，供数据源侧过滤诊断。 */
	public static boolean isJassScriptPath(final String path) {
		return path.toLowerCase(Locale.US).endsWith(".j");
	}

	private static void reportOnce(final String key, final String message) {
		if (REPORTED_KEYS.add(key)) {
			LOGGER.info(message);
		}
	}
}
