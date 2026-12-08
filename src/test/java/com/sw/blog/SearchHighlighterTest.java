package com.sw.blog;

import com.sw.blog.util.SearchHighlighter;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/** v3.6.0 P0 搜索解析与高亮测试 */
class SearchHighlighterTest {

    @Test
    void parsesMultipleTermsAndRejectsJunk() {
        assertEquals(Arrays.asList("java", "spring"), SearchHighlighter.parseTerms("Java  Spring"));
        assertTrue(SearchHighlighter.parseTerms("a").isEmpty());
        assertTrue(SearchHighlighter.parseTerms("   ").isEmpty());
        assertEquals(5, SearchHighlighter.parseTerms("aa bb cc dd ee ff gg").size());
        assertTrue(SearchHighlighter.parseTerms("+a\" <b> --x java").contains("java"));
    }

    @Test
    void escapesHtmlBeforeHighlighting() {
        String raw = "<script>alert('x')</script> Java 教程";
        String out = SearchHighlighter.highlight(raw, Collections.singletonList("java"));
        assertFalse(out.contains("<script>"), out);
        assertTrue(out.contains("&lt;script&gt;"), out);
        assertTrue(out.contains("<mark>Java</mark>"), out);
    }

    @Test
    void highlightsWithoutNestingMarks() {
        String out = SearchHighlighter.highlight("软件协会博客", Arrays.asList("软件", "协会"));
        assertTrue(out.contains("<mark>软件</mark>"), out);
        assertTrue(out.contains("<mark>协会</mark>"), out);
        assertFalse(out.contains("<mark><mark>"), out);
    }

    @Test
    void keywordLikeTermCannotBreakMarkup() {
        String out = SearchHighlighter.highlight("mark 标记", Collections.singletonList("mark"));
        assertEquals("<mark>mark</mark> 标记", out);
    }
}
