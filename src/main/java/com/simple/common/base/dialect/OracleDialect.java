package com.simple.common.base.dialect;


/**
 * @author 高振中
 * @summary 【数据库方言】—— OracleDialect
 * @date 2026-10-30 08:32:52
 **/
public class OracleDialect implements DbDialect {
    @Override
    public String buildPageSql(String sql, int offset, int limit) {
        int endRow = offset + limit;
        return "SELECT * FROM (SELECT t__.*, ROWNUM rn__ FROM (" + sql + ") t__ WHERE ROWNUM <= " + endRow + ") WHERE rn__ > " + offset;
    }
}
