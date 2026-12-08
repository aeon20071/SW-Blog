package com.sw.blog;

import com.sw.blog.common.SWBlogPermission;
import com.sw.blog.service.SWBlogTagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** v3.8.0 工程化：Actuator / OpenAPI / i18n / 缓存接入验证。 */
@SpringBootTest
@AutoConfigureMockMvc
class SWBlogEngineeringIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired CacheManager cacheManager;
    @Autowired SWBlogTagService tagService;

    @Test
    void actuatorHealthAndInfoAreAvailable() throws Exception {
        MvcResult health = mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk()).andReturn();
        assertTrue(body(health).contains("\"status\":\"UP\""), body(health));

        MvcResult info = mvc.perform(get("/actuator/info"))
                .andExpect(status().isOk()).andReturn();
        String text = body(info);
        assertTrue(text.contains("SW-Blog"), text);
        assertTrue(text.contains("databaseMigration"), text);
    }

    @Test
    void openApiDocumentIsAvailable() throws Exception {
        MvcResult result = mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk()).andReturn();
        String text = body(result);
        assertTrue(text.contains("swBlogSession"), text);
        assertTrue(text.contains("SW-Blog API"), text);
        assertNotNull(SWBlogPermission.MEDIA_MANAGE);
    }

    @Test
    void languageSwitchIsReflectedInPage() throws Exception {
        MvcResult en = mvc.perform(get("/?lang=en_US"))
                .andExpect(status().isOk()).andReturn();
        assertTrue(body(en).contains("English"), "英文语言包应生效");

        MvcResult zh = mvc.perform(get("/?lang=zh_CN"))
                .andExpect(status().isOk()).andReturn();
        assertTrue(body(zh).contains("中文"), "中文语言包应生效");
    }

    @Test
    void caffeineCachesAreRegistered() {
        Cache tags = cacheManager.getCache("blogTags");
        Cache categories = cacheManager.getCache("blogCategories");
        assertNotNull(tags, "标签缓存未注册");
        assertNotNull(categories, "分类缓存未注册");

        tagService.findAll();
        assertNotNull(tags.get("all"), "只读标签查询结果应进入缓存");
    }

    private static String body(MvcResult r) throws Exception {
        return r.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }
}
