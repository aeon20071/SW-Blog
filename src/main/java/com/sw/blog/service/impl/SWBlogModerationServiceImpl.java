/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.common.SWBlogRole;
import com.sw.blog.dao.SWBlogModerationLogMapper;
import com.sw.blog.entity.SWBlogModerationLog;
import com.sw.blog.entity.SWBlogModerationResult;
import com.sw.blog.entity.SWBlogModerationTarget;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogModerationService;
import com.sw.blog.service.SWBlogSiteConfigService;
import com.sw.blog.util.ContentRiskAnalyzer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SWBlogModerationServiceImpl implements SWBlogModerationService {

    private static final Logger logger = LoggerFactory.getLogger(SWBlogModerationServiceImpl.class);
    private static final String RULE_VERSION = "v3.5.0";
    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    @Autowired
    private SWBlogSiteConfigService siteConfigService;
    @Autowired
    private SWBlogModerationLogMapper moderationLogMapper;

    @Override
    public boolean isPostAutoEnabled() {
        return on("auto_mod_enabled") && on("auto_mod_post_enabled");
    }

    @Override
    public boolean isCommentAutoEnabled() {
        return on("auto_mod_enabled") && on("auto_mod_comment_enabled");
    }

    @Override
    public SWBlogModerationResult reviewPost(SWBlogUser author, String title, String content) {
        return review(true, author, title, content);
    }

    @Override
    public SWBlogModerationResult reviewComment(SWBlogUser author, String content) {
        return review(false, author, "", content);
    }

    private SWBlogModerationResult review(boolean post, SWBlogUser author, String title, String content) {
        ContentRiskAnalyzer.Config cfg = config();
        ContentRiskAnalyzer.Author ctx = authorContext(author, cfg);
        return ContentRiskAnalyzer.analyze(post, title, content, cfg, ctx);
    }

    @Override
    public void record(String targetType, Long targetId, Long authorId, SWBlogModerationResult result) {
        if (result == null) {
            return;
        }
        try {
            SWBlogModerationLog log = new SWBlogModerationLog();
            log.setTargetType(targetType);
            log.setTargetId(targetId == null ? 0L : targetId);
            log.setAuthorId(authorId == null ? 0L : authorId);
            log.setDecision((byte) result.getDecision().getCode());
            log.setScore(result.getScore());
            log.setReasons(cut(result.reasonText(), 500));
            log.setSample(cut(result.getSample(), 300));
            log.setRuleVersion(RULE_VERSION);
            log.setCostMs((int) Math.min(Integer.MAX_VALUE, result.getCostMs()));
            moderationLogMapper.insert(log);
        } catch (Exception e) {
            // 审核日志是旁路能力，不能让内容发布失败
            logger.warn("自动审核日志写入失败: {}", e.getMessage());
        }
    }

    @Override
    public List<SWBlogModerationLog> recentLogs(int limit) {
        return moderationLogMapper.findRecent(Math.max(1, Math.min(200, limit)));
    }

    @Override
    public List<SWBlogModerationTarget> pendingTargets(int limit) {
        return moderationLogMapper.findPending(Math.max(1, Math.min(100, limit)));
    }

    @Override
    public Map<String, Object> stats() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("todayTotal", nvl(moderationLogMapper.countToday(-1)));
        map.put("todayPass", nvl(moderationLogMapper.countToday(0)));
        map.put("todayPending", nvl(moderationLogMapper.countToday(1)));
        map.put("todayReject", nvl(moderationLogMapper.countToday(2)));
        map.put("postPending", nvl(moderationLogMapper.countPending("post")));
        map.put("commentPending", nvl(moderationLogMapper.countPending("comment")));
        return map;
    }

    private ContentRiskAnalyzer.Config config() {
        ContentRiskAnalyzer.Config cfg = new ContentRiskAnalyzer.Config();
        cfg.blockWords = words(siteConfigService.get("auto_mod_block_words", "博彩,赌博,代考,代写,刷单,办证,发票,裸聊,违禁品"));
        cfg.sensitiveWords = siteConfigService.sensitiveWords();
        cfg.rejectScore = number("auto_mod_reject_score", 80);
        cfg.pendingScore = number("auto_mod_pending_score", 40);
        cfg.minPostLength = number("auto_mod_min_post_length", 30);
        cfg.minCommentLength = number("auto_mod_min_comment_length", 4);
        cfg.maxLinks = number("auto_mod_max_links", 3);
        cfg.trustRole = number("auto_mod_trust_role", 2);
        cfg.trustPoints = number("auto_mod_trust_points", 60);
        cfg.trustDays = number("auto_mod_trust_days", 7);
        cfg.rejectHistory = number("auto_mod_reject_history", 2);
        if (cfg.pendingScore > cfg.rejectScore) {
            cfg.pendingScore = cfg.rejectScore;
        }
        return cfg;
    }

    private ContentRiskAnalyzer.Author authorContext(SWBlogUser author, ContentRiskAnalyzer.Config cfg) {
        if (author == null) {
            return new ContentRiskAnalyzer.Author(0, 0, 0, 0);
        }
        int role = author.getUserRole() == null ? SWBlogRole.MEMBER.getCode() : author.getUserRole();
        int points = author.getUserPoints() == null ? 0 : author.getUserPoints();
        int days = 0;
        Date created = author.getCreateTime();
        if (created != null) {
            days = (int) Math.max(0, (System.currentTimeMillis() - created.getTime()) / DAY_MS);
        }
        Long rejected = 0L;
        try {
            rejected = moderationLogMapper.countRejectedByAuthor(author.getUserId());
        } catch (Exception ignored) {
            // 迁移未执行时不阻断审核
        }
        return new ContentRiskAnalyzer.Author(role, points, days, rejected.intValue());
    }

    private boolean on(String key) {
        return "1".equals(siteConfigService.get(key, "1"));
    }

    private int number(String key, int defaultValue) {
        try {
            String v = siteConfigService.get(key, String.valueOf(defaultValue));
            return v == null || v.trim().isEmpty() ? defaultValue : Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private String[] words(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return new String[0];
        }
        String[] parts = raw.split("[,，]");
        String[] out = new String[parts.length];
        for (int i = 0; i < parts.length; i++) {
            out[i] = parts[i].trim();
        }
        return out;
    }

    private static String cut(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max);
    }

    private static long nvl(Long v) {
        return v == null ? 0L : v;
    }
}
