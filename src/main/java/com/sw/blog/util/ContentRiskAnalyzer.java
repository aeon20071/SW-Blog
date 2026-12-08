/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.util;

import com.sw.blog.common.SWBlogModerationDecision;
import com.sw.blog.entity.SWBlogModerationResult;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 内容风险分析器（v3.5.0）：纯函数、无外部依赖，便于单元测试。
 * 采用可解释的加权评分，命中硬拒绝词直接拒绝；角色信任仅抵扣低风险分，不能豁免违禁词。
 */
public final class ContentRiskAnalyzer {

    private static final Pattern URL = Pattern.compile("(?i)(https?://|www\\.)");
    private static final Pattern PHONE = Pattern.compile("(?<!\\d)1[3-9]\\d{9}(?!\\d)");
    private static final Pattern CONTACT = Pattern.compile("(?i)(微信|weixin|wechat|vx|加微|qq群|加群|群号)");
    private static final Pattern REPEAT = Pattern.compile("(.)\\1{9,}", Pattern.DOTALL);
    private static final Pattern EXCLAIM = Pattern.compile("[!！]{3,}");
    private static final Pattern PURE_DIGIT = Pattern.compile("^[0-9\\s]+$");

    private ContentRiskAnalyzer() {
    }

    /** 规则配置快照，全部来自站点配置。 */
    public static final class Config {
        public String[] blockWords = new String[0];
        public String[] sensitiveWords = new String[0];
        public int rejectScore = 80;
        public int pendingScore = 40;
        public int minPostLength = 30;
        public int minCommentLength = 4;
        public int maxLinks = 3;
        public int trustRole = 2;
        public int trustPoints = 60;
        public int trustDays = 7;
        public int rejectHistory = 2;
    }

    /** 作者上下文。 */
    public static final class Author {
        public int role;
        public int points;
        public int accountDays;
        public int rejectedHistory;

        public Author(int role, int points, int accountDays, int rejectedHistory) {
            this.role = role;
            this.points = points;
            this.accountDays = accountDays;
            this.rejectedHistory = rejectedHistory;
        }
    }

    /**
     * @param post   true=文章，false=评论
     * @param title  标题（评论可为空）
     * @param text   正文
     */
    public static SWBlogModerationResult analyze(boolean post, String title, String text,
                                                 Config cfg, Author author) {
        long start = System.currentTimeMillis();
        SWBlogModerationResult result = new SWBlogModerationResult();
        String body = text == null ? "" : text;
        String header = title == null ? "" : title;
        String lower = (header + "\n" + body).toLowerCase(Locale.ROOT);

        // 1) 硬拒绝词：命中即拒绝，不再抵扣
        for (String word : cfg.blockWords) {
            if (word != null && !word.trim().isEmpty() && lower.contains(word.trim().toLowerCase(Locale.ROOT))) {
                result.setScore(100);
                result.getReasons().add("命中违禁词「" + word.trim() + "」");
                result.getMatchedWords().add(word.trim());
                result.setDecision(SWBlogModerationDecision.REJECT);
                finish(result, body, start);
                return result;
            }
        }

        int score = 0;

        // 2) 普通敏感词：每个 +12，最多 36
        int wordHits = 0;
        for (String word : cfg.sensitiveWords) {
            if (word == null || word.trim().isEmpty()) {
                continue;
            }
            String w = word.trim().toLowerCase(Locale.ROOT);
            if (lower.contains(w)) {
                wordHits++;
                if (result.getMatchedWords().size() < 10) {
                    result.getMatchedWords().add(word.trim());
                }
                if (wordHits == 1) {
                    result.getReasons().add("命中敏感词「" + word.trim() + "」");
                }
            }
        }
        if (wordHits > 0) {
            score += Math.min(36, wordHits * 12);
            if (wordHits > 1) {
                result.getReasons().add("共命中 " + wordHits + " 个敏感词");
            }
        }

        // 3) 外链密度
        int links = count(URL, body);
        if (links > cfg.maxLinks) {
            int extra = Math.min(30, (links - cfg.maxLinks) * 10);
            score += extra;
            result.getReasons().add("外链数量 " + links + " 超过阈值 " + cfg.maxLinks);
        }

        // 4) 联系方式/引流特征（与敏感词独立计分，但不重复计同一模式）
        int phone = count(PHONE, body);
        int contact = count(CONTACT, body);
        if (phone > 0 || contact > 0) {
            score += 18;
            result.getReasons().add("含联系方式或引流引导（手机号 " + phone + " 处、社群引导 " + contact + " 处）");
        }

        // 5) 重复字符堆砌
        if (REPEAT.matcher(body).find()) {
            score += 15;
            result.getReasons().add("存在长串重复字符");
        }

        // 6) 感叹号堆砌（标题党）
        if (count(EXCLAIM, header) > 0 || count(EXCLAIM, body) > 0) {
            score += 8;
            result.getReasons().add("存在连续感叹号");
        }

        // 7) 内容过短 / 纯数字
        int minLength = post ? cfg.minPostLength : cfg.minCommentLength;
        if (stripTags(body).length() < minLength) {
            score += post ? 25 : 10;
            result.getReasons().add("正文过短（少于 " + minLength + " 字）");
        }
        if (PURE_DIGIT.matcher(body.trim()).matches() && !body.trim().isEmpty()) {
            score += 10;
            result.getReasons().add("正文为纯数字");
        }

        // 8) 作者历史与被拒次数
        if (author != null) {
            if (author.rejectedHistory >= cfg.rejectHistory && cfg.rejectHistory > 0) {
                score += 25;
                result.getReasons().add("历史被拒 " + author.rejectedHistory + " 次");
            }
            if (author.accountDays < cfg.trustDays) {
                score += 8;
                result.getReasons().add("新注册账号（未满 " + cfg.trustDays + " 天）");
            }
            if (author.points < cfg.trustPoints) {
                score += 6;
                result.getReasons().add("社区积分低于 " + cfg.trustPoints);
            }
            // 9) 可信角色抵扣，但不能抵消硬拒绝词（已在上面直接返回）
            if (author.role >= cfg.trustRole) {
                score -= 20;
                result.getReasons().add("可信角色抵扣 20 分");
            }
        }

        score = Math.max(0, Math.min(100, score));
        result.setScore(score);

        boolean trusted = author != null && author.role >= cfg.trustRole;
        if (score >= cfg.rejectScore) {
            result.setDecision(SWBlogModerationDecision.REJECT);
        } else if (trusted) {
            // 配置语义：角色达到信任级别的作者直接通过；硬违禁词仍会被拒绝
            result.setDecision(SWBlogModerationDecision.PASS);
        } else if (score >= cfg.pendingScore) {
            result.setDecision(SWBlogModerationDecision.PENDING);
        } else {
            result.setDecision(SWBlogModerationDecision.PASS);
        }
        finish(result, body, start);
        return result;
    }

    private static void finish(SWBlogModerationResult result, String body, long start) {
        String plain = stripTags(body).replaceAll("\\s+", " ").trim();
        result.setSample(plain.length() > 120 ? plain.substring(0, 120) : plain);
        result.setCostMs(Math.max(0, System.currentTimeMillis() - start));
    }

    private static int count(Pattern pattern, String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        Matcher m = pattern.matcher(text);
        int n = 0;
        while (m.find()) {
            n++;
        }
        return n;
    }

    private static String stripTags(String html) {
        return html == null ? "" : html.replaceAll("<[^>]*>", "");
    }
}
