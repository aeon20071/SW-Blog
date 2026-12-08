package com.sw.blog;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sw.blog.common.Constants;
import com.sw.blog.dao.SWBlogBadgeMapper;
import com.sw.blog.dao.SWBlogFollowMapper;
import com.sw.blog.dao.SWBlogNotificationMapper;
import com.sw.blog.dao.SWBlogUserMapper;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogBackupService;
import com.sw.blog.service.SWBlogPointsService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** v3.4.0 P2 集成测试：关注 / 积分等级勋章 / 通知归档 / 备份 / 权限。 */
@SpringBootTest
@AutoConfigureMockMvc
class SWBlogP2IntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired SWBlogUserMapper userMapper;
    @Autowired SWBlogFollowMapper followMapper;
    @Autowired SWBlogNotificationMapper notificationMapper;
    @Autowired SWBlogBadgeMapper badgeMapper;
    @Autowired SWBlogPointsService pointsService;
    @Autowired SWBlogBackupService backupService;
    @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;

    private final ObjectMapper json = new ObjectMapper();

    private Long viewerId;
    private Long targetId;
    private MockHttpSession viewerSession;
    private MockHttpSession ownerSession;

    @BeforeEach
    void setup() {
        viewerId = userMapper.selectByLoginName("man@swa.edu.cn").getUserId();
        targetId = userMapper.selectByLoginName("teacher@swa.edu.cn").getUserId();
        viewerSession = new MockHttpSession();
        viewerSession.setAttribute(Constants.USER_SESSION_KEY, userMapper.selectByPrimaryKey(viewerId));
        ownerSession = new MockHttpSession();
        ownerSession.setAttribute(Constants.USER_SESSION_KEY, userMapper.selectByPrimaryKey(targetId));
        followMapper.delete(viewerId, targetId);
    }

    @AfterEach
    void cleanup() {
        followMapper.delete(viewerId, targetId);
        // 清理测试产生的积分与通知，避免污染演示数据
        badgeMapper.addPoints(viewerId, -1000);
        badgeMapper.addPoints(targetId, -1000);
        notificationMapper.deleteArchived(viewerId);
        notificationMapper.deleteArchived(targetId);
        // 关注类通知未归档，按类型清理（测试账号不会收到真实 follow 通知）
        jdbc.update("delete from tb_sw_blog_notification where type = 'follow' and receiver_id in (?, ?)",
                viewerId, targetId);
    }

    private JsonNode api(MvcResult r) throws Exception {
        String body = r.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return json.readTree(body);
    }

    @Test
    void testFollowToggleAndProfile() throws Exception {
        MvcResult r1 = mvc.perform(post("/follow/toggle/" + targetId).session(viewerSession)).andReturn();
        JsonNode j1 = api(r1);
        assertEquals(200, j1.get("resultCode").asInt(), "关注应成功");
        assertTrue(j1.get("data").get("following").asBoolean());

        MvcResult r2 = mvc.perform(get("/community/profile/" + targetId).session(viewerSession)).andReturn();
        JsonNode j2 = api(r2);
        assertEquals(200, j2.get("resultCode").asInt());
        assertTrue(j2.get("data").get("following").asBoolean());
        assertTrue(j2.get("data").get("level").asInt() >= 1);
        assertNotNull(j2.get("data").get("badges"));

        // 再点一次取消关注
        MvcResult r3 = mvc.perform(post("/follow/toggle/" + targetId).session(viewerSession)).andReturn();
        assertFalse(api(r3).get("data").get("following").asBoolean());
    }

    @Test
    void testNoSelfFollow() throws Exception {
        MvcResult r = mvc.perform(post("/follow/toggle/" + viewerId).session(viewerSession)).andReturn();
        assertEquals(500, api(r).get("resultCode").asInt(), "不能关注自己");
    }

    @Test
    void testNotificationArchiveDelete() throws Exception {
        MvcResult page = mvc.perform(get("/notification/page?page=1&archived=0").session(viewerSession)).andReturn();
        JsonNode j = api(page);
        assertEquals(200, j.get("resultCode").asInt());
        assertTrue(j.get("data").has("list"));
        assertTrue(j.get("data").has("total"));

        // 先产生一条通知（关注目标账号，自己收到不到，但目标账号会收到）
        mvc.perform(post("/follow/toggle/" + targetId).session(viewerSession));
        MvcResult targetPage = mvc.perform(get("/notification/page?page=1&archived=0").session(ownerSession)).andReturn();
        JsonNode tj = api(targetPage);
        assertEquals(200, tj.get("resultCode").asInt());
        long total = tj.get("data").get("total").asLong();
        assertTrue(total >= 1, "被关注者应收到关注通知");

        if (tj.get("data").get("list").size() > 0) {
            long id = tj.get("data").get("list").get(0).get("id").asLong();
            mvc.perform(post("/notification/archive/" + id).session(ownerSession)).andExpect(status().isOk());
            MvcResult archived = mvc.perform(get("/notification/page?page=1&archived=1").session(ownerSession)).andReturn();
            assertTrue(api(archived).get("data").get("total").asLong() >= 1, "归档列表应包含该通知");
            mvc.perform(post("/notification/delete/" + id).session(ownerSession)).andExpect(status().isOk());
        }
    }

    @Test
    void testPointsAndBadges() throws Exception {
        int before = pointsService.getStats(viewerId).getPoints();
        pointsService.addPoints(viewerId, 100);
        int after = pointsService.getStats(viewerId).getPoints();
        assertTrue(after >= before + 100, "积分应累加");
        List<?> badges = pointsService.listBadges(viewerId);
        assertNotNull(badges);
        // 回滚积分，避免污染演示数据
        badgeMapper.addPoints(viewerId, -100);
    }

    @Test
    void testBackupExport() throws Exception {
        List<String> tables = backupService.listTables();
        assertTrue(tables.size() >= 18, "应至少有 18 张业务表，实际 " + tables.size());
        String sql = backupService.exportSql();
        assertTrue(sql.contains("INSERT INTO"), "备份应包含数据");
        assertTrue(sql.contains("tb_sw_blog_user"), "备份应包含用户表");
    }

    @Test
    void testAdminAccessControl() throws Exception {
        MockHttpSession editor = new MockHttpSession();
        editor.setAttribute(Constants.USER_SESSION_KEY, userMapper.selectByLoginName("teacher@swa.edu.cn"));
        mvc.perform(get("/admin/toBackup").session(editor)).andExpect(status().isForbidden());
    }
}
