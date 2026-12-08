package com.sw.blog;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sw.blog.common.Constants;
import com.sw.blog.dao.SWBlogUserMapper;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogSiteConfigService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** v3.5.0 自动审核集成测试：真实发帖/评论链路 + 权限 + 开关回退。 */
@SpringBootTest
@AutoConfigureMockMvc
class SWBlogModerationIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired SWBlogUserMapper userMapper;
    @Autowired JdbcTemplate jdbc;
    @Autowired SWBlogSiteConfigService siteConfigService;

    private final ObjectMapper json = new ObjectMapper();
    private Long memberId;
    private MockHttpSession memberSession;
    private int pointsBefore;
    private boolean hadFirstPostBadge;
    private final List<Long> createdPosts = new ArrayList<>();

    private static final String GOOD = "这是一篇关于软件协会自动审核规则设计的技术分享，"
            + "从风险评分、敏感词识别、可信角色抵扣以及审核日志追溯四个方面完整展开，内容详实且可复现。";

    @BeforeEach
    void setup() {
        SWBlogUser member = userMapper.selectByLoginName("man@swa.edu.cn");
        memberId = member.getUserId();
        pointsBefore = member.getUserPoints() == null ? 0 : member.getUserPoints();
        hadFirstPostBadge = Boolean.TRUE.equals(jdbc.queryForObject(
                "select count(1) > 0 from tb_sw_blog_user_badge b join tb_sw_blog_badge d on b.badge_id = d.badge_id "
                        + "where b.user_id = ? and d.badge_code = 'first_post'", Boolean.class, memberId));
        memberSession = session(member);
        siteConfigService.save("auto_mod_enabled", "1", "");
        siteConfigService.save("auto_mod_post_enabled", "1", "");
        siteConfigService.save("auto_mod_comment_enabled", "1", "");
    }

    @AfterEach
    void cleanup() {
        for (Long id : createdPosts) {
            jdbc.update("delete from tb_sw_blog_post_tag where post_id = ?", id);
            jdbc.update("delete from tb_sw_blog_post_revision where post_id = ?", id);
            jdbc.update("delete from tb_sw_blog_post_view where post_id = ?", id);
            jdbc.update("delete from tb_post_collect_record where post_id = ?", id);
            jdbc.update("delete from tb_sw_blog_reaction where target_id = ? and target_type like 'post%'", id);
            jdbc.update("delete from tb_sw_blog_notification where post_id = ?", id);
            jdbc.update("delete from tb_post_comment where post_id = ?", id);
            jdbc.update("delete from tb_sw_blog_post where post_id = ?", id);
            jdbc.update("delete from tb_sw_blog_moderation_log where target_type = 'post' and target_id = ?", id);
        }
        jdbc.update("delete from tb_sw_blog_moderation_log "
                + "where author_id = ? and create_time > date_sub(now(), interval 5 minute)", memberId);
        jdbc.update("delete from tb_post_comment where comment_body like ?", "%自动审核集成测试%");
        jdbc.update("update tb_sw_blog_user set user_points = ? where user_id = ?", pointsBefore, memberId);
        if (!hadFirstPostBadge) {
            jdbc.update("delete from tb_sw_blog_user_badge where user_id = ? and badge_id = "
                    + "(select badge_id from (select badge_id from tb_sw_blog_badge where badge_code='first_post') t)", memberId);
        }
        siteConfigService.save("auto_mod_enabled", "1", "");
        siteConfigService.save("auto_mod_post_enabled", "1", "");
        siteConfigService.save("auto_mod_comment_enabled", "1", "");
    }

    private MockHttpSession session(SWBlogUser user) {
        MockHttpSession s = new MockHttpSession();
        s.setAttribute(Constants.USER_SESSION_KEY, user);
        s.setAttribute(Constants.VERIFY_CODE_KEY, "modtest");
        return s;
    }

    private JsonNode api(MvcResult r) throws Exception {
        return json.readTree(r.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    private MultiValueMap<String, String> postForm(String title, String content) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("postTitle", title);
        form.add("postContent", content);
        form.add("postCategoryId", "2");
        form.add("verifyCode", "modtest");
        form.add("postSummary", "自动审核集成测试");
        form.add("postCover", "");
        form.add("tags", "");
        form.add("saveDraft", "false");
        form.add("scheduledTime", "");
        return form;
    }

    @Test
    void blockedPostIsRejectedWithReasonAndLogged() throws Exception {
        MvcResult result = mvc.perform(post("/addPost")
                .session(memberSession).params(postForm("自动审核集成测试违禁词", GOOD + "博彩推广")))
                .andExpect(status().isOk()).andReturn();
        JsonNode body = api(result);
        assertNotEquals(200, body.path("resultCode").asInt());
        assertTrue(body.path("message").asText().contains("自动审核"));

        Long count = jdbc.queryForObject("select count(1) from tb_sw_blog_moderation_log "
                + "where target_type='post' and decision=2 and author_id=? and reasons like ?",
                Long.class, memberId, "%博彩%");
        assertEquals(1L, count);
        Long posts = jdbc.queryForObject("select count(1) from tb_sw_blog_post where post_title like ?",
                Long.class, "%自动审核集成测试违禁词%");
        assertEquals(0L, posts);
    }

    @Test
    void normalPostPassesAndLogsDecision() throws Exception {
        MvcResult result = mvc.perform(post("/addPost")
                .session(memberSession).params(postForm("自动审核集成测试正常文章", GOOD)))
                .andExpect(status().isOk()).andReturn();
        assertEquals(200, api(result).path("resultCode").asInt());

        Long id = jdbc.queryForObject("select max(post_id) from tb_sw_blog_post where post_title = ?",
                Long.class, "自动审核集成测试正常文章");
        assertNotNull(id);
        createdPosts.add(id);
        Byte status = jdbc.queryForObject("select post_status from tb_sw_blog_post where post_id = ?", Byte.class, id);
        assertEquals(1, status.intValue());

        Integer logged = jdbc.queryForObject("select count(1) from tb_sw_blog_moderation_log "
                + "where target_type='post' and target_id=? and decision=0", Integer.class, id);
        assertEquals(1, logged);
    }

    @Test
    void blockedCommentIsDropped() throws Exception {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("postId", "1");
        form.add("commentBody", "自动审核集成测试：博彩广告");
        form.add("verifyCode", "modtest");
        MvcResult result = mvc.perform(post("/replyPost").session(memberSession).params(form))
                .andExpect(status().isOk()).andReturn();
        assertNotEquals(200, api(result).path("resultCode").asInt());

        Long comments = jdbc.queryForObject("select count(1) from tb_post_comment where comment_body like ?",
                Long.class, "%自动审核集成测试%");
        assertEquals(0L, comments);
        Long logs = jdbc.queryForObject("select count(1) from tb_sw_blog_moderation_log "
                + "where target_type='comment' and decision=2 and sample like ?",
                Long.class, "%自动审核集成测试%");
        assertEquals(1L, logs);
    }

    @Test
    void moderationConsoleRequiresWebmaster() throws Exception {
        SWBlogUser owner = userMapper.selectByLoginName("swa@swa.edu.cn");
        mvc.perform(get("/admin/toModeration").session(session(owner))).andExpect(status().isOk());
        mvc.perform(get("/admin/toModeration").session(memberSession)).andExpect(status().isForbidden());
    }

    /** 回归：待审评论必须使用 comment_create_time 列，且能渲染到审核台。 */
    @Test
    void moderationConsoleRendersPendingComment() throws Exception {
        String body = "自动审核集成测试待审评论渲染";
        Long anyPostId = jdbc.queryForObject("select min(post_id) from tb_sw_blog_post", Long.class);
        jdbc.update("insert into tb_post_comment (post_id, comment_user_id, comment_body, comment_status) "
                + "values (?, ?, ?, 0)", anyPostId, memberId, body);

        SWBlogUser owner = userMapper.selectByLoginName("swa@swa.edu.cn");
        MvcResult result = mvc.perform(get("/admin/toModeration").session(session(owner)))
                .andExpect(status().isOk()).andReturn();
        String html = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertTrue(html.contains("待审内容（最近 20 条）"), "审核台应渲染待审内容区");
        assertTrue(html.contains(body), "审核台应展示待审评论内容");
        assertFalse(html.contains("Whitelabel Error Page"), "审核台不应落入错误页");
    }

    @Test
    void switchOffFallsBackToLegacyRoleRule() throws Exception {
        siteConfigService.save("auto_mod_enabled", "0", "");
        try {
            MvcResult result = mvc.perform(post("/addPost")
                    .session(memberSession).params(postForm("自动审核集成测试开关关闭", GOOD)))
                    .andExpect(status().isOk()).andReturn();
            assertEquals(200, api(result).path("resultCode").asInt());
            Long id = jdbc.queryForObject("select max(post_id) from tb_sw_blog_post where post_title = ?",
                    Long.class, "自动审核集成测试开关关闭");
            assertNotNull(id);
            createdPosts.add(id);
            Byte status = jdbc.queryForObject("select post_status from tb_sw_blog_post where post_id = ?", Byte.class, id);
            assertEquals(0, status.intValue()); // 会员仍按原策略待审
        } finally {
            siteConfigService.save("auto_mod_enabled", "1", "");
        }
    }
}
