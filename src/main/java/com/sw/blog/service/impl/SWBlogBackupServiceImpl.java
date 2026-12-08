/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.common.Constants;
import com.sw.blog.entity.SWBlogSnapshot;
import com.sw.blog.service.SWBlogBackupService;
import com.sw.blog.service.SWBlogBackupSqlGuard;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** 数据备份与恢复：基于 JdbcTemplate 的纯 JDBC 实现，v3.6.0 增加恢复前快照与自动回滚。 */
@Service
public class SWBlogBackupServiceImpl implements SWBlogBackupService {

    private static final Logger log = LoggerFactory.getLogger(SWBlogBackupServiceImpl.class);

    /** 业务表前缀：v2.5 前的 tb_post_* 与品牌统一后的 tb_sw_blog_* 都要备份。 */
    private static final String[] TABLE_PREFIXES = {"tb_sw_blog_", "tb_post_"};

    /** 最多保留 5 份快照，避免磁盘无限增长 */
    private static final int MAX_SNAPSHOTS = 5;

    private static final Pattern SNAPSHOT_NAME =
            Pattern.compile("snapshot_\\d{8}_\\d{6}_\\d{3}_[a-z]+\\.sql");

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
        sb.append("-- 生成时间: ").append(new Date()).append("\n");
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
            if (i > 1) {
                cols.append(',');
                vals.append(',');
            }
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
        if (value == null) {
            return "";
        }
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
        // 先校验再快照：危险脚本不应该触发一次无意义的回滚
        SWBlogBackupSqlGuard.validate(sql);
        String snapshot = createSnapshot("restore");
        try {
            int executed = executeSql(sql);
            verifyCoreTables();
            return executed;
        } catch (Exception e) {
            log.error("SQL 恢复失败，正在回滚到快照 {}", snapshot, e);
            String rollbackError = null;
            try {
                executeSql(readSnapshot(snapshot));
            } catch (Exception rollback) {
                rollbackError = rollback.getMessage();
                log.error("自动回滚失败，快照 {} 已保留，请手动恢复", snapshot, rollback);
            }
            throw new IllegalStateException(rollbackError == null
                    ? "SQL 恢复失败，已自动回滚到恢复前状态"
                    : "SQL 恢复失败且自动回滚失败，请使用快照 " + snapshot + " 手动恢复", e);
        }
    }

    @Override
    public String createSnapshot(String reason) {
        File dir = new File(Constants.BACKUP_DIC);
        if (!dir.exists() && !dir.mkdirs() && !dir.exists()) {
            throw new IllegalStateException("快照目录创建失败：" + dir.getAbsolutePath());
        }
        String tag = reason == null ? "manual" : reason.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        if (tag.isEmpty()) {
            tag = "manual";
        }
        String name = "snapshot_" + new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date())
                + "_" + tag + ".sql";
        try {
            String sql = "-- reason: " + tag + "\n" + exportSql();
            Files.write(Paths.get(dir.getPath(), name), sql.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("创建快照失败", e);
        }
        pruneSnapshots();
        return name;
    }

    @Override
    public List<SWBlogSnapshot> listSnapshots() {
        File dir = new File(Constants.BACKUP_DIC);
        File[] files = dir.listFiles((d, n) -> SNAPSHOT_NAME.matcher(n).matches());
        List<SWBlogSnapshot> result = new ArrayList<>();
        if (files == null) {
            return result;
        }
        for (File file : files) {
            SWBlogSnapshot item = new SWBlogSnapshot();
            item.setFileName(file.getName());
            item.setCreateTime(file.lastModified());
            item.setSize(file.length());
            item.setReason("manual");
            try (java.io.BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
                String first = reader.readLine();
                if (first != null && first.startsWith("-- reason:")) {
                    item.setReason(first.substring("-- reason:".length()).trim());
                }
            } catch (IOException ignored) {
                // 快照元信息读取失败不影响列表展示
            }
            result.add(item);
        }
        result.sort(Comparator.comparingLong(SWBlogSnapshot::getCreateTime).reversed());
        return result;
    }

    @Override
    public int restoreSnapshot(String fileName) {
        File file = safeSnapshotFile(fileName);
        String sql = readSnapshot(file);
        SWBlogBackupSqlGuard.validate(sql);
        int executed = executeSql(sql);
        verifyCoreTables();
        return executed;
    }

    @Override
    public boolean deleteSnapshot(String fileName) {
        File file = safeSnapshotFile(fileName);
        return file.delete();
    }

    private File safeSnapshotFile(String fileName) {
        if (fileName == null || !SNAPSHOT_NAME.matcher(fileName).matches()) {
            throw new IllegalArgumentException("非法的快照文件名");
        }
        return new File(Constants.BACKUP_DIC, fileName);
    }

    private String readSnapshot(String fileName) {
        return readSnapshot(safeSnapshotFile(fileName));
    }

    private String readSnapshot(File file) {
        if (!file.exists() || !file.isFile()) {
            throw new IllegalArgumentException("快照不存在");
        }
        try {
            return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("读取快照失败", e);
        }
    }

    private void pruneSnapshots() {
        List<SWBlogSnapshot> snapshots = listSnapshots();
        for (int i = MAX_SNAPSHOTS; i < snapshots.size(); i++) {
            File old = new File(Constants.BACKUP_DIC, snapshots.get(i).getFileName());
            // noinspection ResultOfMethodCallIgnored
            old.delete();
        }
    }

    private int executeSql(String sql) {
        final int[] executed = {0};
        jdbcTemplate.execute((Statement statement) -> {
            for (String stmt : SWBlogBackupSqlGuard.split(sql)) {
                statement.execute(stmt);
                executed[0]++;
            }
            return null;
        });
        return executed[0];
    }

    /** 恢复后必须仍有完整的核心表与非空用户，否则视为恢复失败并回滚 */
    private void verifyCoreTables() {
        Integer count = jdbcTemplate.queryForObject(
                "select count(1) from information_schema.tables where table_schema = database() "
                        + "and table_name in ('tb_sw_blog_user','tb_sw_blog_post','tb_sw_blog_site_config')",
                Integer.class);
        if (count == null || count < 3) {
            throw new IllegalStateException("恢复后核心表缺失");
        }
        Long users = jdbcTemplate.queryForObject("select count(1) from tb_sw_blog_user", Long.class);
        if (users == null || users == 0) {
            throw new IllegalStateException("恢复后用户表为空，已判定为异常备份");
        }
    }
}
