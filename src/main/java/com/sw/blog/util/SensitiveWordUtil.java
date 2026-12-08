/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.util;

/** 敏感词替换工具（v3.2.0 P1 评论治理）。 */
public final class SensitiveWordUtil {

    private SensitiveWordUtil() {
    }

    /** 命中敏感词时逐字符替换为 *；词表为空或文本为空时原样返回。 */
    public static String replace(String text, String[] words) {
        if (text == null || words == null || words.length == 0) {
            return text;
        }
        String result = text;
        for (String word : words) {
            if (word == null || word.isEmpty()) {
                continue;
            }
            if (result.contains(word)) {
                StringBuilder mask = new StringBuilder();
                for (int i = 0; i < word.length(); i++) {
                    mask.append('*');
                }
                result = result.replace(word, mask.toString());
            }
        }
        return result;
    }

    /** 是否包含敏感词 */
    public static boolean contains(String text, String[] words) {
        if (text == null || words == null) {
            return false;
        }
        for (String word : words) {
            if (word != null && !word.isEmpty() && text.contains(word)) {
                return true;
            }
        }
        return false;
    }
}
