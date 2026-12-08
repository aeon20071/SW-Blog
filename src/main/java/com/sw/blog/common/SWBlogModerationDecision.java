/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.common;

/** 自动审核结论（v3.5.0）。 */
public enum SWBlogModerationDecision {

    PASS(0, "自动通过"),
    PENDING(1, "转人工审核"),
    REJECT(2, "自动拒绝");

    private final int code;
    private final String label;

    SWBlogModerationDecision(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static SWBlogModerationDecision of(int code) {
        for (SWBlogModerationDecision d : values()) {
            if (d.code == code) {
                return d;
            }
        }
        return PENDING;
    }
}
