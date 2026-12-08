/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.controller.rest;

import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.service.SWBlogPostService;
import com.sw.blog.service.SWBlogSiteConfigService;
import com.sw.blog.util.HtmlSanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.text.SimpleDateFormat;
import java.util.List;

/** SEO 分发端点（v3.2.0 P1）：sitemap.xml / robots.txt / rss.xml。 */
@Controller
public class SWBlogSeoController {

    @Autowired
    private SWBlogPostService postService;
    @Autowired
    private SWBlogSiteConfigService siteConfigService;

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    @ResponseBody
    public String sitemap() {
        String base = baseUrl();
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        sb.append(urlNode(base + "/", new java.util.Date(), "1.0", "daily"));
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
        for (SWBlogPost p : postService.getAllPublishedForSitemap()) {
            sb.append(urlNode(base + "/detail/" + p.getPostId(),
                    p.getLastUpdateTime() == null ? new java.util.Date() : p.getLastUpdateTime(),
                    "0.8", "weekly"));
        }
        sb.append("</urlset>");
        return sb.toString();
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    @ResponseBody
    public String robots() {
        String base = baseUrl();
        return "User-agent: *\n"
                + "Allow: /\n"
                + "Disallow: /admin/\n"
                + "Disallow: /login\n"
                + "Disallow: /register\n"
                + "\nSitemap: " + base + "/sitemap.xml\n";
    }

    @GetMapping(value = "/rss.xml", produces = MediaType.APPLICATION_XML_VALUE)
    @ResponseBody
    public String rss() {
        String base = baseUrl();
        String siteName = siteConfigService.get("site_name", "SW-Blog");
        String desc = siteConfigService.get("site_description", "软件协会官方博客");
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<rss version=\"2.0\"><channel>\n");
        sb.append("<title>").append(xml(siteName)).append("</title>\n");
        sb.append("<link>").append(xml(base)).append("</link>\n");
        sb.append("<description>").append(xml(desc)).append("</description>\n");
        for (SWBlogPost p : postService.getLatestPublished(20)) {
            String link = base + "/detail/" + p.getPostId();
            String summary = StringUtilsHasText(p.getPostSummary()) ? p.getPostSummary() : stripHtml(p.getPostContent());
            sb.append("<item>\n");
            sb.append("<title>").append(xml(p.getPostTitle())).append("</title>\n");
            sb.append("<link>").append(xml(link)).append("</link>\n");
            sb.append("<guid isPermaLink=\"true\">").append(xml(link)).append("</guid>\n");
            sb.append("<description>").append(xml(summary)).append("</description>\n");
            sb.append("<pubDate>").append(xml(fmt.format(p.getCreateTime() == null ? new java.util.Date() : p.getCreateTime()))).append("</pubDate>\n");
            sb.append("</item>\n");
        }
        sb.append("</channel></rss>");
        return sb.toString();
    }

    private String urlNode(String loc, java.util.Date lastMod, String priority, String changefreq) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
        return "<url>\n<loc>" + xml(loc) + "</loc>\n"
                + "<lastmod>" + fmt.format(lastMod) + "</lastmod>\n"
                + "<changefreq>" + changefreq + "</changefreq>\n"
                + "<priority>" + priority + "</priority>\n</url>\n";
    }

    private String baseUrl() {
        return siteConfigService.get("site_url", "http://localhost:8080");
    }

    private static boolean StringUtilsHasText(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private static String stripHtml(String html) {
        if (html == null) {
            return "";
        }
        String text = HtmlSanitizer.clean(html).replaceAll("<[^>]+>", "").trim();
        return text.length() > 120 ? text.substring(0, 120) : text;
    }

    private static String xml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }
}
