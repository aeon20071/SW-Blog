/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * v3.6.0 P0：恢复脚本安全校验与语句切分。
 * 纯静态实现，不依赖 Spring，便于单元测试。
 */
public final class SWBlogBackupSqlGuard {

    private SWBlogBackupSqlGuard() {
    }

    private static final Pattern[] DENY_PATTERNS = {
            Pattern.compile("drop\\s+database"),
            Pattern.compile("(create|alter|drop|rename)\\s+user"),
            Pattern.compile("grant\\s"),
            Pattern.compile("revoke\\s"),
            Pattern.compile("set\\s+password"),
            Pattern.compile("into\\s+(outfile|dumpfile)"),
            Pattern.compile("load_file\\s*\\("),
            Pattern.compile("set\\s+(global|@@global|persist)"),
            Pattern.compile("rename\\s+table"),
            Pattern.compile("truncate\\s+table"),
            Pattern.compile("alter\\s+table"),
            Pattern.compile("(create|drop)\\s+(trigger|procedure|event|function|view)"),
            Pattern.compile("delete\\s+from\\s+[`\\w.]+\\s*(;|$)")
    };

    /** 备份脚本自身含 DROP TABLE IF EXISTS，只放行这一种形式 */
    private static final Pattern BARE_DROP_TABLE = Pattern.compile("drop\\s+table\\s+(?!if\\s+exists)");

    private static String normalized(String sql) {
        String noLineComment = sql.replaceAll("(?m)--[^\\r\\n]*", " ");
        String noBlockComment = noLineComment.replaceAll("(?s)/\\*.*?\\*/", " ");
        return noBlockComment.toLowerCase(Locale.ROOT);
    }

    /** 危险语句直接抛出 IllegalArgumentException */
    public static void validate(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL 内容为空");
        }
        String text = normalized(sql);
        for (Pattern pattern : DENY_PATTERNS) {
            if (pattern.matcher(text).find()) {
                throw new IllegalArgumentException("SQL 包含不允许执行的语句：" + pattern.pattern());
            }
        }
        if (BARE_DROP_TABLE.matcher(text).find()) {
            throw new IllegalArgumentException("SQL 包含不允许执行的语句：DROP TABLE（仅允许 DROP TABLE IF EXISTS）");
        }
    }

    /** 按分号切分，忽略单引号/双引号内的分号与转义字符 */
    public static List<String> split(String sql) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inSingle = false;
        boolean inDouble = false;
        boolean escaped = false;
        for (int i = 0; i < sql.length(); i++) {
            char c = sql.charAt(i);
            if (escaped) {
                current.append(c);
                escaped = false;
                continue;
            }
            if (c == '\\' && (inSingle || inDouble)) {
                current.append(c);
                escaped = true;
                continue;
            }
            if (c == '\'' && !inDouble) {
                inSingle = !inSingle;
                current.append(c);
                continue;
            }
            if (c == '"' && !inSingle) {
                inDouble = !inDouble;
                current.append(c);
                continue;
            }
            if (c == ';' && !inSingle && !inDouble) {
                addStatement(statements, current.toString());
                current.setLength(0);
                continue;
            }
            current.append(c);
        }
        addStatement(statements, current.toString());
        return statements;
    }

    private static void addStatement(List<String> statements, String raw) {
        String stmt = raw.trim();
        if (stmt.isEmpty() || stmt.startsWith("--") || stmt.startsWith("/*")) {
            return;
        }
        statements.add(stmt);
    }
}
