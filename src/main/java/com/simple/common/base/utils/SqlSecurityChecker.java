package com.simple.common.base.utils;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SQL安全检查工具类（零误伤版） 先剥离所有字符串字面量，再检查纯SQL语法部分 完全兼容所有合法SQL，包括包含关键字的字符串查询
 **/
public final class SqlSecurityChecker {
	private SqlSecurityChecker() {}

	/**
	 * 匹配独立危险关键字，前后不能是字母/数字/下划线，忽略大小写
	 */
	private static final Set<String> DANGER_TOKENS = Set.of("grant", "revoke", "exec", "execute", "call", "insert", "delete", "update", "drop", "truncate", "alter", "create", "replace");
	private static final Pattern DANGER_PATTERN = Pattern.compile("(?<!\\w)(" + String.join("|", DANGER_TOKENS) + ")(?!\\w)", Pattern.CASE_INSENSITIVE);

	/**
	 * 检查SQL片段是否安全
	 */
	public static void check(String sqlFragment) {
		if (sqlFragment == null || sqlFragment.isBlank()) {
			return;
		}
		// 第一步：剥离所有单引号字符串（原有逻辑保留不动）
		String pureSql = removeStringLiterals(sqlFragment);
		// 第二步：正则匹配独立危险关键字
		Matcher matcher = DANGER_PATTERN.matcher(pureSql);
		if (matcher.find()) {
			String hitWord = matcher.group();
			throw new IllegalArgumentException(String.format("动态SQL片段禁止包含DDL/DML操作关键字 [%s]，修改操作请使用参数化实体更新接口，禁止拼接原生修改语句", hitWord));
		}
	}

	/**
	 * 剥离SQL中的所有字符串字面量（处理转义单引号）
	 */
	private static String removeStringLiterals(String sql) {
		StringBuilder sb = new StringBuilder(sql.length());
		boolean inString = false;

		for (int i = 0; i < sql.length(); i++) {
			char c = sql.charAt(i);
			if (c == '\'') {
				// 处理转义单引号 ''
				if (i + 1 < sql.length() && sql.charAt(i + 1) == '\'') {
					i++; // 跳过第二个单引号
					continue;
				}
				inString = !inString;
				continue;
			}
			if (!inString) {
				sb.append(c);
			}
		}
		return sb.toString();
	}

	public static void main(String[] args) {
		check("AND a.name like 'UPDATE%' AND b.code = 'DELETE'");
		check("delete AND a.name like 'UPDATE%' AND b.code = 'DELETE'");
	}
}
