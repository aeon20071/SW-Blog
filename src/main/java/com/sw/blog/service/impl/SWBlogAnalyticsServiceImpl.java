/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogAnalyticsMapper;
import com.sw.blog.entity.SWBlogAnalytics;
import com.sw.blog.service.SWBlogAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;

@Service
public class SWBlogAnalyticsServiceImpl implements SWBlogAnalyticsService {

    @Autowired
    private SWBlogAnalyticsMapper mapper;

    @Override
    public SWBlogAnalytics getAnalytics() {
        SWBlogAnalytics a = new SWBlogAnalytics();
        Map<String, Object> sum = mapper.summary();
        if (sum != null) {
            a.setTotalPv(num(sum.get("totalPv")));
            a.setTotalUv(num(sum.get("totalUv")));
            a.setTodayPv(num(sum.get("todayPv")));
            a.setTodayUv(num(sum.get("todayUv")));
            a.setWeekPv(num(sum.get("weekPv")));
            a.setWeekUv(num(sum.get("weekUv")));
        }
        a.setTrend(nonNull(mapper.trend(7)));
        a.setSources(nonNull(mapper.sources(8)));
        a.setHotPosts(nonNull(mapper.hotPosts(10)));
        return a;
    }

    private static long num(Object o) {
        return o instanceof Number ? ((Number) o).longValue() : 0L;
    }

    private static <T> java.util.List<T> nonNull(java.util.List<T> list) {
        return list == null ? Collections.<T>emptyList() : list;
    }
}
