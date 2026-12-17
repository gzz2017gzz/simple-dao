package com.simple.common.base.dialect;

/**
 * @author 高振中
 * @summary 【数据库方言】—— PostgreSqlDialect
 * @date 2026-10-30 08:32:52
 **/
public class PostgreSqlDialect implements DbDialect {
    @Override
    public String buildPageSql(String sql, int offset, int limit) {
        return sql + " LIMIT " + limit + " OFFSET " + offset;
    }
}
