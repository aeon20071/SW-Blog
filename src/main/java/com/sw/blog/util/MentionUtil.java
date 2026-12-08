/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 评论 @提及解析（v3.7.0 P1）。 */
public final class MentionUtil {

    /** @昵称：昵称允许中文、字母、数字、下划线，2-20 字符 */
    private static final Pattern MENTION = Pattern.compile("@([\\u4e00-\\u9fa5A-Za-z0-9_]{2,20})");

    private MentionUtil() {
    }

    /** 提取被 @ 的昵称（去重，保持出现顺序） */
    public static List<String> parse(String text) {
        List<String> names = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return names;
        }
        Set<String> seen = new LinkedHashSet<>();
        Matcher m = MENTION.matcher(text);
        while (m.find()) {
            if (seen.add(m.group(1))) {
                names.add(m.group(1));
            }
        }
        return names;
    }

    /** 生成 mention_user_ids：逗号分隔的用户 id */
    public static String joinUserIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Long id : userIds) {
            if (id == null) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(id);
        }
        return sb.toString();
    }

    /** 解析 mention_user_ids */
    public static List<Long> parseUserIds(String raw) {
        List<Long> ids = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return ids;
        }
        for (String s : raw.split(",")) {
            try {
                ids.add(Long.valueOf(s.trim()));
            } catch (NumberFormatException ignored) {
                // 忽略脏数据
            }
        }
        return ids;
    }
}
