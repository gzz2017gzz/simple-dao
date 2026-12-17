package com.simple.common.base.dialect;

/**
 * @author 高振中
 * @summary 【数据库方言】—— SqlServerDialect
 * @date 2026-10-30 08:32:52
 **/
public class SqlServerDialect implements DbDialect {
    @Override
    public String buildPageSql(String sql, int offset, int limit) {
        return sql + " OFFSET " + offset + " ROWS FETCH NEXT " + limit + " ROWS ONLY";
    }
}
