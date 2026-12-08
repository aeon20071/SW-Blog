/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.entity;

import com.sw.blog.common.SWBlogModerationDecision;

import java.util.ArrayList;
import java.util.List;

/** 一次自动审核的结果（v3.5.0）。 */
public class SWBlogModerationResult {

    private SWBlogModerationDecision decision = SWBlogModerationDecision.PASS;
    private int score;
    private List<String> reasons = new ArrayList<>();
    private List<String> matchedWords = new ArrayList<>();
    private long costMs;
    private String sample = "";

    public SWBlogModerationDecision getDecision() {
        return decision;
    }

    public void setDecision(SWBlogModerationDecision decision) {
        this.decision = decision;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public List<String> getReasons() {
        return reasons;
    }

    public void setReasons(List<String> reasons) {
        this.reasons = reasons;
    }

    public List<String> getMatchedWords() {
        return matchedWords;
    }

    public void setMatchedWords(List<String> matchedWords) {
        this.matchedWords = matchedWords;
    }

    public long getCostMs() {
        return costMs;
    }

    public void setCostMs(long costMs) {
        this.costMs = costMs;
    }

    public String getSample() {
        return sample;
    }

    public void setSample(String sample) {
        this.sample = sample;
    }

    /** 面向作者/后台的简短说明。 */
    public String reasonText() {
        if (reasons == null || reasons.isEmpty()) {
            return "内容检查通过";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < reasons.size() && i < 5; i++) {
            if (i > 0) {
                sb.append("；");
            }
            sb.append(reasons.get(i));
        }
        return sb.toString();
    }
}
