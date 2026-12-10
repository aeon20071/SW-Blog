package com.sw.blog;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** v3.6.0 P0 独立搜索页端到端测试 */
@SpringBootTest
@AutoConfigureMockMvc
class SWBlogSearchIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void setup() {
        jdbc.update("insert into tb_sw_blog_post "
                        + "(publish_user_id, post_title, post_summary, post_cover, post_slug, "
                        + " post_content, post_category_id, post_category_name, post_status, "
                        + " create_time, last_update_time) "
                        + "values (7, ?, ?, '', '', ?, 1, '分享', 1, now(), now())",
                "搜索专项测试文章 唯一标记", "这是搜索专项测试的摘要 唯一标记", "正文内容 唯一标记");
    }

    @AfterEach
    void cleanup() {
        jdbc.update("delete from tb_sw_blog_post where post_title like '%搜索专项测试文章%'");
    }

    @Test
    void searchPageReturnsHighlightedResult() throws Exception {
        MvcResult result = mvc.perform(get("/search").param("keyword", "搜索专项"))
                .andExpect(status().isOk()).andReturn();
        String html = result.getResponse().getContentAsString();
        assertTrue(html.contains("<mark>搜索专项</mark>"), html.substring(0, Math.min(500, html.length())));
        // v3.12.0 i18n：结果数走消息键 search.result.found，渲染为纯文本而非 <strong> 标签
        assertTrue(html.contains("找到 1 篇"), html);
    }

    @Test
    void multipleTermsAreAnded() throws Exception {
        MvcResult hit = mvc.perform(get("/search").param("keyword", "搜索专项 唯一标记"))
                .andExpect(status().isOk()).andReturn();
        assertTrue(hit.getResponse().getContentAsString().contains("找到 1 篇"));

        MvcResult miss = mvc.perform(get("/search").param("keyword", "搜索专项 完全不存在的词"))
                .andExpect(status().isOk()).andReturn();
        assertTrue(miss.getResponse().getContentAsString().contains("没有找到匹配的文章"));
    }

    @Test
    void escapesMaliciousKeywordAndHandlesShortKeyword() throws Exception {
        MvcResult xss = mvc.perform(get("/search").param("keyword", "<script>alert(1)</script>"))
                .andExpect(status().isOk()).andReturn();
        assertFalse(xss.getResponse().getContentAsString().contains("<script>alert(1)</script>"));

        MvcResult shortTerm = mvc.perform(get("/search").param("keyword", "a"))
                .andExpect(status().isOk()).andReturn();
        assertTrue(shortTerm.getResponse().getContentAsString().contains("关键词至少需要 2 个字符"));
    }

    @Test
    void emptyKeywordRendersSearchPage() throws Exception {
        mvc.perform(get("/search")).andExpect(status().isOk());
    }
}
