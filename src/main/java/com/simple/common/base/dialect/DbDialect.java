package com.simple.common.base.dialect;

import java.sql.Connection;
import java.sql.SQLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.simple.common.base.UserIdProvider;

/**
 * @author 高振中
 * @summary 【数据库方言】—— 只封装分页语法差异
 * @date 2026-04-23
 */

public interface DbDialect {
	Logger log = LoggerFactory.getLogger(UserIdProvider.class);

	/** 分页 SQL */
	String buildPageSql(String sql, int offset, int limit);

	// ============ 工厂方法 ============

	static DbDialect of(Connection conn, String configDialect) {

		// 1. 显式配置优先
		if (configDialect != null && !configDialect.isBlank()) {
			return fromName(configDialect);
		}
		// 2. 自动检测
		if (conn != null) {
			String name;
			try {
				name = conn.getMetaData().getDatabaseProductName().toLowerCase();
				if (name.contains("postgresql"))
					return new PostgreSqlDialect();
				if (name.contains("sqlserver") || name.contains("mssql"))
					return new SqlServerDialect();
				if (name.contains("oracle"))
					return new OracleDialect();
				// 3. MySQL、H2、SQLite 等直接走兜底
				return new MySqlDialect();
			} catch (SQLException e) {
				log.warn("连接数据库失败: {}", e.getMessage());
			}

		}
		return null;
	}

	private static DbDialect fromName(String name) {
		return switch (name.toLowerCase()) {
		case "mysql", "mariadb", "h2", "sqlite" -> new MySqlDialect();
		case "postgresql", "postgres" -> new PostgreSqlDialect();
		case "sqlserver", "mssql" -> new SqlServerDialect();
		case "oracle" -> new OracleDialect();
		default -> new MySqlDialect();
		};
	}
}