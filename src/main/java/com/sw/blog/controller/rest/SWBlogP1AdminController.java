/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.controller.rest;

import com.sw.blog.common.Constants;
import com.sw.blog.entity.SWBlogAnalytics;
import com.sw.blog.entity.SWBlogMedia;
import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogAnalyticsService;
import com.sw.blog.service.SWBlogAuditLogService;
import com.sw.blog.service.SWBlogMediaService;
import com.sw.blog.service.SWBlogSiteConfigService;
import com.sw.blog.service.SWBlogSubscriptionService;
import com.sw.blog.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** v3.7.0 P1 后台：站点数据分析 / 媒体库 / 订阅概况。 */
@Controller
@RequestMapping("/admin")
public class SWBlogP1AdminController {

    @Autowired
    private SWBlogAnalyticsService analyticsService;
    @Autowired
    private SWBlogMediaService mediaService;
    @Autowired
    private SWBlogAuditLogService auditLogService;
    @Autowired
    private SWBlogSiteConfigService siteConfigService;
    @Autowired
    private SWBlogSubscriptionService subscriptionService;

    /** 站点数据分析 */
    @GetMapping("/toAnalytics")
    public String toAnalytics(Model model) {
        SWBlogAnalytics analytics = analyticsService.getAnalytics();
        model.addAttribute("analytics", analytics);
        model.addAttribute("active", "analytics");
        model.addAttribute("enabled", siteConfigService.get("analytics_enabled", "1"));
        return "admin/analytics";
    }

    /** 分析数据 JSON（供图表异步刷新） */
    @GetMapping("/analytics/data")
    @ResponseBody
    public SWBlogAnalytics analyticsData() {
        return analyticsService.getAnalytics();
    }

    /** 媒体库 */
    @GetMapping("/toMedia")
    public String toMedia(@RequestParam(value = "page", required = false, defaultValue = "1") int page, Model model) {
        PageResult result = mediaService.list(Math.max(1, page));
        model.addAttribute("mediaPage", result);
        model.addAttribute("storage", mediaService.storage());
        model.addAttribute("active", "media");
        return "admin/media";
    }

    /** 删除媒体（同时删物理文件） */
    @PostMapping("/media/delete/{mediaId}")
    @ResponseBody
    public Map<String, Object> deleteMedia(@PathVariable("mediaId") Long mediaId, HttpServletRequest request) {
        SWBlogMedia media = mediaService.getById(mediaId);
        boolean ok = mediaService.delete(mediaId);
        if (ok && media != null) {
            auditLogService.record(request.getSession(), ipOf(request), "media.delete", "media", mediaId,
                    media.getFileName());
        }
        Map<String, Object> result = new HashMap<>();
        result.put("success", ok);
        result.put("message", ok ? "已删除" : "删除失败，文件不存在");
        return result;
    }

    /** 订阅概况（供站点设置页展示） */
    @GetMapping("/subscription/summary")
    @ResponseBody
    public Map<String, Object> subscriptionSummary() {
        Map<String, Object> map = new HashMap<>();
        map.put("enabled", subscriptionService.isEnabled());
        return map;
    }

    private static String ipOf(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip.length() > 60 ? ip.substring(0, 60) : ip;
    }
}
