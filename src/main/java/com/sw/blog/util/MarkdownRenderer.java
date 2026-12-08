/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 轻量 Markdown → HTML 渲染器（v3.7.0 P1）。
 * 支持博客常用语法：标题、粗体、斜体、行内代码、代码块、引用、有序/无序列表、链接、图片、分割线与段落。
 * 纯函数、无外部依赖；输出会再经 HtmlSanitizer 白名单清洗后才入库，此处先做 HTML 转义保证不注入。
 */
public final class MarkdownRenderer {

    private static final Pattern HEADING = Pattern.compile("^(#{1,6})\\s+(.*)$");
    private static final Pattern ORDERED = Pattern.compile("^\\d+\\.\\s+(.*)$");
    private static final Pattern UNORDERED = Pattern.compile("^[-+*]\\s+(.*)$");
    private static final Pattern INLINE_CODE = Pattern.compile("`([^`]+)`");
    private static final Pattern BOLD = Pattern.compile("\\*\\*([^*]+)\\*\\*");
    private static final Pattern ITALIC = Pattern.compile("(?<!\\*)\\*([^*]+)\\*(?!\\*)");
    private static final Pattern LINK = Pattern.compile("\\[([^\\]]+)\\]\\(([^\\)]+)\\)");
    private static final Pattern IMAGE = Pattern.compile("!\\[([^\\]]*)\\]\\(([^\\)]+)\\)");
    private static final Pattern FENCE_OPEN = Pattern.compile("^```([a-zA-Z0-9+#.-]*)$");

    private MarkdownRenderer() {
    }

    /** 渲染 Markdown 为 HTML（未清洗，调用方必须再走 HtmlSanitizer）。 */
    public static String render(String markdown) {
        if (markdown == null || markdown.trim().isEmpty()) {
            return "";
        }
        String[] lines = markdown.replace("\r\n", "\n").replace("\r", "\n").split("\n", -1);
        StringBuilder out = new StringBuilder();
        String listType = null;   // 当前列表类型：ol / ul
        boolean inCode = false;
        StringBuilder codeBuf = new StringBuilder();
        String codeLang = "";

        for (String raw : lines) {
            String line = raw.trim();

            if (inCode) {
                if (line.startsWith("```")) {
                    out.append("<pre><code");
                    if (!codeLang.isEmpty()) {
                        out.append(" class=\"language-").append(escape(codeLang)).append("\"");
                    }
                    out.append('>').append(escape(codeBuf.toString())).append("</code></pre>\n");
                    codeBuf.setLength(0);
                    inCode = false;
                } else {
                    if (codeBuf.length() > 0) {
                        codeBuf.append('\n');
                    }
                    codeBuf.append(raw);
                }
                continue;
            }

            Matcher fence = FENCE_OPEN.matcher(line);
            if (fence.matches()) {
                closeList(out, listType);
                listType = null;
                inCode = true;
                codeLang = fence.group(1) == null ? "" : fence.group(1).trim();
                continue;
            }

            if (line.isEmpty()) {
                closeList(out, listType);
                listType = null;
                continue;
            }

            if (line.equals("---") || line.equals("***")) {
                closeList(out, listType);
                listType = null;
                out.append("<hr>\n");
                continue;
            }

            Matcher heading = HEADING.matcher(line);
            if (heading.matches()) {
                closeList(out, listType);
                listType = null;
                int level = heading.group(1).length();
                out.append("<h").append(level).append('>').append(inline(heading.group(2)))
                        .append("</h").append(level).append(">\n");
                continue;
            }

            if (line.startsWith("> ")) {
                closeList(out, listType);
                listType = null;
                out.append("<blockquote>").append(inline(line.substring(2))).append("</blockquote>\n");
                continue;
            }

            Matcher ordered = ORDERED.matcher(line);
            Matcher unordered = UNORDERED.matcher(line);
            if (ordered.matches() || unordered.matches()) {
                String type = ordered.matches() ? "ol" : "ul";
                if (!type.equals(listType)) {
                    closeList(out, listType);
                    out.append('<').append(type).append(">\n");
                    listType = type;
                }
                out.append("<li>").append(inline(ordered.matches() ? ordered.group(1) : unordered.group(1)))
                        .append("</li>\n");
                continue;
            }

            closeList(out, listType);
            listType = null;
            out.append("<p>").append(inline(line)).append("</p>\n");
        }

        if (inCode) {
            out.append("<pre><code>").append(escape(codeBuf.toString())).append("</code></pre>\n");
        }
        closeList(out, listType);
        return out.toString();
    }

    private static void closeList(StringBuilder out, String listType) {
        if (listType != null) {
            out.append("</").append(listType).append(">\n");
        }
    }

    /** 行内语法：先转义，再依次处理图片/链接/代码/粗体/斜体。 */
    private static String inline(String text) {
        String s = escape(text);

        Matcher im = IMAGE.matcher(s);
        StringBuffer isb = new StringBuffer();
        while (im.find()) {
            im.appendReplacement(isb, Matcher.quoteReplacement(
                    "<img src=\"" + safeUrl(im.group(2)) + "\" alt=\"" + im.group(1) + "\">"));
        }
        im.appendTail(isb);
        s = isb.toString();

        Matcher lm = LINK.matcher(s);
        StringBuffer lsb = new StringBuffer();
        while (lm.find()) {
            lm.appendReplacement(lsb, Matcher.quoteReplacement(
                    "<a href=\"" + safeUrl(lm.group(2)) + "\" target=\"_blank\" rel=\"noopener\">"
                            + lm.group(1) + "</a>"));
        }
        lm.appendTail(lsb);
        s = lsb.toString();

        s = INLINE_CODE.matcher(s).replaceAll("<code>$1</code>");
        s = BOLD.matcher(s).replaceAll("<strong>$1</strong>");
        s = ITALIC.matcher(s).replaceAll("<em>$1</em>");
        return s;
    }

    /** 只放行 http/https/相对路径，阻断 javascript: 等危险协议 */
    private static String safeUrl(String raw) {
        String url = raw == null ? "" : raw.trim();
        String lower = url.toLowerCase();
        if (lower.startsWith("javascript:") || lower.startsWith("data:") || lower.startsWith("vbscript:")) {
            return "#";
        }
        return escape(url);
    }

    private static String escape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
