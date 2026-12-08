/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.util;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

/**
 * 富文本正文白名单清洗（v3.1.0，修复存储型 XSS）。
 *
 * <p>详情页使用 th:utext 输出正文，因此写入前与展示前都必须清洗：
 * 只保留排版类标签与安全属性，script / iframe / on* 事件 / javascript: 链接一律剥离。
 * 站内相对地址（/upload/**、/detail/**）保留，方便编辑器上传图片后正常显示。</p>
 */
public final class HtmlSanitizer {

    private static final Safelist SAFELIST = Safelist.relaxed()
            .addTags("img", "figure", "figcaption", "hr", "pre", "code", "h1", "h2", "h3", "h4", "h5", "h6")
            .addAttributes("img", "src", "alt", "title", "width", "height")
            .addAttributes("a", "href", "title", "target", "rel")
            .addAttributes("div", "class")
            .addAttributes("span", "class")
            .addAttributes("td", "colspan", "rowspan")
            .addAttributes("th", "colspan", "rowspan")
            .addProtocols("a", "href", "http", "https", "mailto")
            .addProtocols("img", "src", "http", "https")
            .preserveRelativeLinks(true);

    private HtmlSanitizer() {
    }

    /** 返回清洗后的安全 HTML；输入为空时返回空串。 */
    public static String clean(String html) {
        if (html == null || html.isEmpty()) {
            return "";
        }
        // 非空 baseUri + preserveRelativeLinks 才能保留 /upload/** 这类站内相对图片地址
        return Jsoup.clean(html, "http://localhost/", SAFELIST);
    }
}
