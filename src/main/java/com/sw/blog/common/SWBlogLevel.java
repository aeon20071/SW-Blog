/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.common;

/** 社区等级（v3.4.0）：由积分换算，与权限角色相互独立，纯展示与激励用途。 */
public final class SWBlogLevel {

    /** 各等级起始积分：Lv1=0, Lv2=60, Lv3=180, Lv4=400, Lv5=800, Lv6=1500 */
    private static final int[] THRESHOLDS = {0, 60, 180, 400, 800, 1500};
    private static final String[] LABELS = {"见习会员", "活跃会员", "资深会员", "协会骨干", "社区达人", "博客元老"};

    private SWBlogLevel() {
    }

    public static int fromPoints(Integer points) {
        int p = points == null ? 0 : Math.max(0, points);
        int level = 1;
        for (int i = 1; i < THRESHOLDS.length; i++) {
            if (p >= THRESHOLDS[i]) {
                level = i + 1;
            } else {
                break;
            }
        }
        return level;
    }

    public static String labelOf(int level) {
        int idx = Math.max(1, Math.min(LEVELS, level)) - 1;
        return LABELS[idx];
    }

    /** 升到下一级还差多少积分；已满级返回 0。 */
    public static int pointsToNext(Integer points) {
        int p = points == null ? 0 : Math.max(0, points);
        int level = fromPoints(p);
        if (level >= LEVELS) {
            return 0;
        }
        return THRESHOLDS[level] - p;
    }

    /** 当前等级区间起点积分。 */
    public static int currentFloor(Integer points) {
        return THRESHOLDS[fromPoints(points) - 1];
    }

    /** 下一等级区间起点积分；已满级返回当前起点。 */
    public static int nextFloor(Integer points) {
        int level = fromPoints(points);
        return THRESHOLDS[Math.min(level, LEVELS - 1)];
    }

    public static final int LEVELS = THRESHOLDS.length;
}
