package com.etheller.warsmash.viewer5;

import java.util.ArrayList;
import java.util.List;

import com.etheller.warsmash.datasources.DataSource;

/**
 * 可替换纹理、阴影与模型路径的统一解析。
 * 候选顺序为原路径优先、DDS 仅当数据源确认存在；分隔符同时尝试反斜杠与正斜杠形式，
 * 大小写由具体数据源负责（CASC 内部统一小写，MPQ 哈希大小写不敏感）。
 */
public final class TexturePathResolver {

	private TexturePathResolver() {
	}

	/** 返回数据源中真实存在的候选路径，全部缺失时返回原路径供调用方做有界诊断。 */
	public static String resolve(final DataSource dataSource, final String path) {
		for (final String candidate : candidates(path)) {
			if (dataSource.has(candidate)) {
				return candidate;
			}
		}
		return path;
	}

	/** 判断原路径或其 DDS 变体在数据源中是否存在。 */
	public static boolean exists(final DataSource dataSource, final String path) {
		for (final String candidate : candidates(path)) {
			if (dataSource.has(candidate)) {
				return true;
			}
		}
		return false;
	}

	/** 生成去重后的候选列表：两种分隔符形式的原路径，以及其 DDS 变体。 */
	private static List<String> candidates(final String path) {
		final List<String> result = new ArrayList<>();
		if (path == null) {
			return result;
		}
		addForms(result, path);
		final int dotIndex = path.lastIndexOf('.');
		if (dotIndex != -1) {
			addForms(result, path.substring(0, dotIndex) + ".dds");
		}
		return result;
	}

	/** 把同一路径的反斜杠与正斜杠形式加入候选，重复项跳过。 */
	private static void addForms(final List<String> result, final String path) {
		addUnique(result, path);
		addUnique(result, path.replace('\\', '/'));
		addUnique(result, path.replace('/', '\\'));
	}

	private static void addUnique(final List<String> result, final String path) {
		if (!result.contains(path)) {
			result.add(path);
		}
	}
}
