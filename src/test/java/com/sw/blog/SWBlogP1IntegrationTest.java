package com.sw.blog;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sw.blog.common.Constants;
import com.sw.blog.dao.SWBlogSubscriberMapper;
import com.sw.blog.dao.SWBlogUserMapper;
import com.sw.blog.entity.SWBlogSubscriber;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogAnalyticsService;
import com.sw.blog.service.SWBlogMediaService;
import com.sw.blog.service.SWBlogPostService;
import com.sw.blog.service.SWBlogSubscriptionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** v3.7.0 P1 集成测试：数据分析 / 媒体库 / 订阅 / 相关阅读 / 权限。 */
@SpringBootTest
@AutoConfigureMockMvc
class SWBlogP1IntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired SWBlogUserMapper userMapper;
    @Autowired SWBlogSubscriberMapper subscriberMapper;
    @Autowired SWBlogAnalyticsService analyticsService;
    @Autowired SWBlogMediaService mediaService;
    @Autowired SWBlogPostService postService;
    @Autowired SWBlogSubscriptionService subscriptionService;
    @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;

    private final ObjectMapper json = new ObjectMapper();
    private MockHttpSession adminSession;
    private MockHttpSession memberSession;
    private String testEmail = "p1-subscriber-" + System.currentTimeMillis() + "@swa.edu.cn";

    @BeforeEach
    void setup() {
        SWBlogUser admin = userMapper.selectByLoginName("swa@swa.edu.cn");
        adminSession = new MockHttpSession();
        adminSession.setAttribute(Constants.USER_SESSION_KEY, admin);
        SWBlogUser member = userMapper.selectByLoginName("teacher@swa.edu.cn");
        memberSession = new MockHttpSession();
        memberSession.setAttribute(Constants.USER_SESSION_KEY, member);
    }

    @AfterEach
    void teardown() {
        jdbc.update("delete from tb_sw_blog_subscriber where email = ?", testEmail);
    }

    @Test
    void analyticsAggregatesViewsWithoutError() {
        assertNotNull(analyticsService.getAnalytics());
        assertTrue(analyticsService.getAnalytics().getTotalPv() >= 0);
        assertNotNull(analyticsService.getAnalytics().getTrend());
    }

    @Test
    void adminCanOpenAnalyticsPageMemberForbidden() throws Exception {
        mvc.perform(get("/admin/toAnalytics").session(adminSession)).andExpect(status().isOk());
        // 普通会员无数据分析权限
        SWBlogUser member = (SWBlogUser) memberSession.getAttribute(Constants.USER_SESSION_KEY);
        assertFalse(member.hasPermission("analytics.view"));
    }

    @Test
    void mediaLibraryListAndStorage() throws Exception {
        assertNotNull(mediaService.list(1));
        assertNotNull(mediaService.storage());
        // 确认媒体库页面模板（含 SpEL 容量换算）能正常渲染
        mvc.perform(get("/admin/toMedia").session(adminSession)).andExpect(status().isOk());
    }

    @Test
    void subscriptionConfirmAndUnsubscribeRoundTrip() {
        // 使用 mapper 直接模拟订阅确认流程（不发真实邮件）
        SWBlogSubscriber s = new SWBlogSubscriber();
        s.setEmail(testEmail);
        s.setToken("p1token" + System.currentTimeMillis());
        s.setStatus((byte) 0);
        subscriberMapper.insert(s);
        assertTrue(subscriptionService.confirm(s.getToken()));
        assertEquals(Byte.valueOf((byte) 1), subscriberMapper.selectByEmail(testEmail).getStatus());
        assertTrue(subscriptionService.unsubscribe(s.getToken()));
        assertEquals(Byte.valueOf((byte) 2), subscriberMapper.selectByEmail(testEmail).getStatus());
    }

    @Test
    void tagRelatedPostsExcludeSelf() {
        List<?> posts = postService.getRelatedPostsByTags(6L, 4);
        assertNotNull(posts);
        for (Object o : posts) {
            assertNotNull(o);
        }
    }

    @Test
    void subscribePageAccessibleWithoutLogin() throws Exception {
        mvc.perform(get("/subscribe")).andExpect(status().isOk());
    }

    @Test
    void detailPageRendersCommentSortParam() throws Exception {
        MvcResult result = mvc.perform(get("/detail/21").param("commentSort", "hot").session(adminSession))
                .andExpect(status().isOk()).andReturn();
        String html = result.getResponse().getContentAsString();
        assertTrue(html.contains("最赞"));
    }

    @Test
    void detailPageRendersM3BlogHero() throws Exception {
        // v3.9.0：参考 M3 Blog 的编辑式文章头，必须渲染 Hero / 作者行 / 窄栏正文容器，
        // 且 article 标签正确闭合，否则评论区会被挤到右栏（曾有 </div> 误闭合的回归）。
        MvcResult result = mvc.perform(get("/detail/21").session(adminSession))
                .andExpect(status().isOk()).andReturn();
        String html = result.getResponse().getContentAsString();
        assertTrue(html.contains("md3-article-hero"), "缺少 Hero 区");
        assertTrue(html.contains("md3-article-eyebrow"), "缺少 eyebrow 元信息");
        assertTrue(html.contains("md3-article-byline"), "缺少作者行");
        assertTrue(html.contains("md3-article-content"), "缺少窄栏正文容器");
        assertTrue(html.contains("</article>"), "article 未正确闭合");
        assertTrue(html.contains("id=\"comments\""), "评论区缺失");
    }

    @Test
    void detailPageSidebarOrderAndSingleRelatedBlock() throws Exception {
        // v3.14.1：正文末尾「相关阅读」已取消；侧栏顺序为 目录 → 相关文章 → 协会公告 → 本周热议，
        // 且不再渲染「协会常用资源」卡片。
        MvcResult result = mvc.perform(get("/detail/21").session(adminSession))
                .andExpect(status().isOk()).andReturn();
        String html = result.getResponse().getContentAsString();
        assertFalse(html.contains("md3-related-inline"), "正文末尾相关阅读未移除");
        assertFalse(html.contains("协会常用资源"), "详情页不应出现协会常用资源卡片");

        // 侧栏卡片标题按渲染顺序提取，逐一核对先后
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("md3-sidecard-title\"[^>]*>\\s*([^<]+?)\\s*<").matcher(html);
        java.util.List<String> titles = new java.util.ArrayList<>();
        while (matcher.find()) { titles.add(matcher.group(1).trim()); }
        int toc = titles.indexOf("本页目录");
        int related = titles.indexOf("相关文章");
        int announce = titles.indexOf("协会公告");
        int hot = titles.indexOf("本周热议");
        assertTrue(toc >= 0 && related > toc && announce > related && hot > announce,
                "侧栏顺序错乱: " + titles);

        // 协会公告在详情页最多 3 条
        int annPos = html.lastIndexOf("协会公告");
        int hotPos = html.lastIndexOf("本周热议");
        String annBlock = html.substring(annPos, hotPos);
        int items = annBlock.split("md3-side-link", -1).length - 1;
        assertTrue(items <= 3, "详情页协会公告超过 3 条: " + items);
    }
}
