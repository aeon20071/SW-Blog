/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.entity;

import java.util.List;
import java.util.Map;

/** 站点数据分析汇总（v3.7.0 P1）。 */
public class SWBlogAnalytics {

    private long totalPv;
    private long totalUv;
    private long todayPv;
    private long todayUv;
    private long weekPv;
    private long weekUv;
    /** 近 N 天 [{day:'2026-12-08', pv:10, uv:8}] */
    private List<Map<String, Object>> trend;
    /** 来源分布 [{referer:'baidu.com', cnt:12}] */
    private List<Map<String, Object>> sources;
    /** 热门文章 [{postId, postTitle, views}] */
    private List<Map<String, Object>> hotPosts;

    public long getTotalPv() {
        return totalPv;
    }

    public void setTotalPv(long totalPv) {
        this.totalPv = totalPv;
    }

    public long getTotalUv() {
        return totalUv;
    }

    public void setTotalUv(long totalUv) {
        this.totalUv = totalUv;
    }

    public long getTodayPv() {
        return todayPv;
    }

    public void setTodayPv(long todayPv) {
        this.todayPv = todayPv;
    }

    public long getTodayUv() {
        return todayUv;
    }

    public void setTodayUv(long todayUv) {
        this.todayUv = todayUv;
    }

    public long getWeekPv() {
        return weekPv;
    }

    public void setWeekPv(long weekPv) {
        this.weekPv = weekPv;
    }

    public long getWeekUv() {
        return weekUv;
    }

    public void setWeekUv(long weekUv) {
        this.weekUv = weekUv;
    }

    public List<Map<String, Object>> getTrend() {
        return trend;
    }

    public void setTrend(List<Map<String, Object>> trend) {
        this.trend = trend;
    }

    public List<Map<String, Object>> getSources() {
        return sources;
    }

    public void setSources(List<Map<String, Object>> sources) {
        this.sources = sources;
    }

    public List<Map<String, Object>> getHotPosts() {
        return hotPosts;
    }

    public void setHotPosts(List<Map<String, Object>> hotPosts) {
        this.hotPosts = hotPosts;
    }
}
