package com.sw.blog;

import com.sw.blog.common.SWBlogModerationDecision;
import com.sw.blog.entity.SWBlogModerationResult;
import com.sw.blog.util.ContentRiskAnalyzer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** v3.5.0 自动审核规则引擎单元测试（无 Spring 上下文）。 */
class ContentRiskAnalyzerTest {

    private ContentRiskAnalyzer.Config cfg() {
        ContentRiskAnalyzer.Config c = new ContentRiskAnalyzer.Config();
        c.blockWords = new String[]{"博彩", "代考"};
        c.sensitiveWords = new String[]{"广告", "加群"};
        c.rejectScore = 80;
        c.pendingScore = 40;
        c.minPostLength = 30;
        c.minCommentLength = 4;
        c.maxLinks = 3;
        c.trustRole = 2;
        c.trustPoints = 60;
        c.trustDays = 7;
        c.rejectHistory = 2;
        return c;
    }

    private static final String GOOD = "这是一篇关于 Spring Boot 自动审核规则设计的完整技术分享，"
            + "文章从风险评分、敏感词识别、可信角色抵扣以及审核日志追溯四个方面展开，内容详实且可复现。";

    @Test
    void normalPostPasses() {
        ContentRiskAnalyzer.Author author = new ContentRiskAnalyzer.Author(0, 100, 60, 0);
        SWBlogModerationResult r = ContentRiskAnalyzer.analyze(true, "自动审核设计实践", GOOD, cfg(), author);
        assertEquals(SWBlogModerationDecision.PASS, r.getDecision());
        assertTrue(r.getScore() < 40);
        assertTrue(r.getCostMs() >= 0);
    }

    @Test
    void blockedWordAlwaysRejectsEvenForTrustedAuthor() {
        ContentRiskAnalyzer.Author author = new ContentRiskAnalyzer.Author(4, 9999, 900, 0);
        SWBlogModerationResult r = ContentRiskAnalyzer.analyze(true, "测试标题", GOOD + "博彩网站推广", cfg(), author);
        assertEquals(SWBlogModerationDecision.REJECT, r.getDecision());
        assertEquals(100, r.getScore());
        assertTrue(r.reasonText().contains("博彩"));
    }

    @Test
    void spamLikeContentGoesPending() {
        String spam = "点击 http://a.com http://b.com http://c.com http://d.com http://e.com 加群广告";
        ContentRiskAnalyzer.Author author = new ContentRiskAnalyzer.Author(0, 0, 1, 0);
        SWBlogModerationResult r = ContentRiskAnalyzer.analyze(false, "", spam, cfg(), author);
        assertEquals(SWBlogModerationDecision.PENDING, r.getDecision());
        assertTrue(r.getScore() >= 40 && r.getScore() < 100);
        assertFalse(r.getMatchedWords().isEmpty());
    }

    @Test
    void trustedRoleBypassesLowRiskButNotHardBlock() {
        ContentRiskAnalyzer.Author author = new ContentRiskAnalyzer.Author(3, 0, 1, 0);
        SWBlogModerationResult r = ContentRiskAnalyzer.analyze(
                true, "标题", GOOD + " http://a.com http://b.com http://c.com http://d.com", cfg(), author);
        assertEquals(SWBlogModerationDecision.PASS, r.getDecision());
    }

    @Test
    void repeatedCharactersRaiseScore() {
        String spam = GOOD + "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
        ContentRiskAnalyzer.Author author = new ContentRiskAnalyzer.Author(0, 100, 60, 0);
        SWBlogModerationResult r = ContentRiskAnalyzer.analyze(true, "标题", spam, cfg(), author);
        assertTrue(r.getScore() >= 15);
        assertTrue(r.reasonText().contains("重复字符"));
    }
}
