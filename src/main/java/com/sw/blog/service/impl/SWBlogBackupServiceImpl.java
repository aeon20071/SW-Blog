/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.service.SWBlogBackupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** 数据备份与恢复：基于 JdbcTemplate 的纯 JDBC 实现，不依赖 mysqldump。 */
@Service
public class SWBlogBackupServiceImpl implements SWBlogBackupService {

    /** 业务表前缀：v2.5 前的 tb_post_* 与品牌统一后的 tb_sw_blog_* 都要备份。 */
    private static final String[] TABLE_PREFIXES = {"tb_sw_blog_", "tb_post_"};

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<String> listTables() {
        List<String> tables = jdbcTemplate.queryForList(
                "select table_name from information_schema.tables "
                        + "where table_schema = database() order by table_name", String.class);
        List<String> result = new ArrayList<>();
        if (tables != null) {
            for (String t : tables) {
                if (t == null || t.endsWith("_bak_v5") || t.endsWith("_bak")) {
                    continue; // 跳过历史备份表，避免恢复时把旧数据写回
                }
                for (String prefix : TABLE_PREFIXES) {
                    if (t.startsWith(prefix)) {
                        result.add(t);
                        break;
                    }
                }
            }
        }
        return result;
    }

    @Override
    public String exportSql() {
        StringBuilder sb = new StringBuilder();
        sb.append("-- SW-Blog 数据备份\n");
        sb.append("-- 生成时间: ").append(new java.util.Date()).append("\n");
        sb.append("SET NAMES utf8mb4;\n\n");
        List<String> tables = listTables();
        if (tables.isEmpty()) {
            return sb.toString();
        }
        for (String table : tables) {
            String safeTable = quoteIdentifier(table);
            sb.append("-- 表结构: ").append(table).append("\n");
            sb.append("DROP TABLE IF EXISTS ").append(safeTable).append(";\n");
            // SHOW CREATE TABLE 返回两列（表名 / 建表语句），取第二列
            List<String> ddl = jdbcTemplate.query("SHOW CREATE TABLE " + safeTable,
                    (rs, rowNum) -> rs.getString(2));
            if (ddl != null && !ddl.isEmpty() && ddl.get(0) != null) {
                sb.append(ddl.get(0)).append(";\n\n");
            }
            sb.append("-- 表数据: ").append(table).append("\n");
            List<String> rows = jdbcTemplate.query("SELECT * FROM " + safeTable, (rs, rowNum) -> toInsertSql(table, rs));
            if (rows != null) {
                for (String row : rows) {
                    sb.append(row).append('\n');
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private String toInsertSql(String table, ResultSet rs) throws java.sql.SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int count = meta.getColumnCount();
        StringBuilder cols = new StringBuilder();
        StringBuilder vals = new StringBuilder();
        for (int i = 1; i <= count; i++) {
            if (i > 1) { cols.append(','); vals.append(','); }
            cols.append(quoteIdentifier(meta.getColumnLabel(i)));
            Object value = rs.getObject(i);
            if (value == null) {
                vals.append("NULL");
            } else if (value instanceof Number || value instanceof Boolean) {
                vals.append(value);
            } else {
                vals.append('\'').append(escapeSql(String.valueOf(value))).append('\'');
            }
        }
        return "INSERT INTO " + quoteIdentifier(table) + " (" + cols + ") VALUES (" + vals + ");";
    }

    private String escapeSql(String value) {
        if (value == null) { return ""; }
        return value.replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    /** 只允许简单标识符，防止表名注入。 */
    private String quoteIdentifier(String name) {
        if (name == null || !name.matches("[A-Za-z0-9_]+")) {
            throw new IllegalArgumentException("非法表名");
        }
        return "`" + name + "`";
    }

    @Override
    public int restore(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL 内容为空");
        }
        // 安全约束：禁止危险语句，避免上传脚本删库或改权限
        String lower = sql.toLowerCase(Locale.ROOT);
        if (lower.contains("drop database") || lower.contains("create user")
                || lower.contains("grant ") || lower.contains("into outfile")) {
            throw new IllegalArgumentException("SQL 包含不允许执行的语句");
        }
        final int[] executed = {0};
        jdbcTemplate.execute((Statement statement) -> {
            // 用分号切分，逐条执行，避免 MyBatis 多语句开关依赖
            for (String part : sql.split(";")) {
                String stmt = part.trim();
                if (!stmt.isEmpty() && !stmt.startsWith("--")) {
                    statement.execute(stmt);
                    executed[0]++;
                }
            }
            return null;
        });
        return executed[0];
    }
}
