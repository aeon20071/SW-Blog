package com.sw.blog;

import com.sw.blog.util.MarkdownRenderer;
import com.sw.blog.util.HtmlSanitizer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** v3.7.0 P1：Markdown 渲染与白名单清洗测试。 */
class MarkdownRendererTest {

    @Test
    void rendersHeadingsAndEmphasis() {
        String html = MarkdownRenderer.render("# 标题\n\n这是 **粗体** 和 *斜体*。");
        assertTrue(html.contains("<h1>标题</h1>"));
        assertTrue(html.contains("<strong>粗体</strong>"));
        assertTrue(html.contains("<em>斜体</em>"));
    }

    @Test
    void rendersListsAndCode() {
        String html = MarkdownRenderer.render("- 第一项\n- 第二项\n\n```java\nint x = 1;\n```");
        assertTrue(html.contains("<ul>"));
        assertTrue(html.contains("<li>第一项</li>"));
        assertTrue(html.contains("<pre><code"));
        assertTrue(html.contains("int x = 1;"));
    }

    @Test
    void escapesHtmlAndBlocksJavascript() {
        String html = MarkdownRenderer.render("<script>alert(1)</script>\n\n[点我](javascript:alert(1))");
        assertTrue(html.contains("&lt;script&gt;"));
        assertFalse(html.contains("<script>"));
        assertFalse(html.contains("href=\"javascript:"));
        String safe = HtmlSanitizer.clean(html);
        assertFalse(safe.contains("<script"));
        assertFalse(safe.contains("javascript:"));
    }

    @Test
    void sanitizerKeepsMarkdownStructure() {
        String md = "## 小标题\n\n> 引用内容\n\n---\n\n[链接](https://example.com)";
        String html = HtmlSanitizer.clean(MarkdownRenderer.render(md));
        assertTrue(html.contains("<h2>"));
        assertTrue(html.contains("<blockquote>"));
        assertTrue(html.contains("<hr>"));
        assertTrue(html.contains("https://example.com"));
    }
}
