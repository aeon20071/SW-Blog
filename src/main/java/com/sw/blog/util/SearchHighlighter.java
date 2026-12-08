/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * v3.6.0 P0 搜索高亮：先做 HTML 转义再高亮，杜绝摘要里的标签造成 XSS。
 */
public final class SearchHighlighter {

    private SearchHighlighter() {
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    /** 把原文转义后，用 &lt;mark&gt; 包裹所有命中的搜索词 */
    public static String highlight(String raw, List<String> terms) {
        String escaped = escape(raw);
        if (terms == null || terms.isEmpty()) {
            return escaped;
        }
        List<String> valid = terms.stream()
                .filter(t -> t != null && !t.trim().isEmpty())
                .map(SearchHighlighter::escape)
                .distinct()
                .collect(Collectors.toList());
        if (valid.isEmpty()) {
            return escaped;
        }
        String regex = valid.stream().map(Pattern::quote).collect(Collectors.joining("|"));
        Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        Matcher matcher = pattern.matcher(escaped);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(sb, "<mark>" + Matcher.quoteReplacement(matcher.group()) + "</mark>");
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    /** 解析搜索词：按空白切分，过滤过短/过长/特殊字符，最多 5 个 */
    public static List<String> parseTerms(String keyword) {
        List<String> terms = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return terms;
        }
        String cleaned = keyword.replaceAll("[\\\\+<>~*\\\"@():;]", " ").trim();
        if (cleaned.length() > 60) {
            cleaned = cleaned.substring(0, 60);
        }
        for (String part : cleaned.split("\\s+")) {
            String term = part.trim();
            if (term.length() >= 2 && term.length() <= 30) {
                terms.add(term.toLowerCase(Locale.ROOT));
            }
            if (terms.size() >= 5) {
                break;
            }
        }
        return terms;
    }
}
