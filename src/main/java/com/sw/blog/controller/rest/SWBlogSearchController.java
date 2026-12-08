/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.controller.rest;

import com.sw.blog.entity.SWBlogPostCategory;
import com.sw.blog.service.SWBlogPostCategoryService;
import com.sw.blog.service.SWBlogSearchService;
import com.sw.blog.util.SearchHighlighter;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/** v3.6.0 P0：独立搜索页，替代首页的 keyword 混排 */
@Controller
public class SWBlogSearchController {

    @Resource
    private SWBlogSearchService searchService;

    @Resource
    private SWBlogPostCategoryService categoryService;

    @GetMapping("/search")
    public String search(HttpServletRequest request,
                         @RequestParam(value = "keyword", required = false) String keyword,
                         @RequestParam(value = "categoryId", required = false) Long categoryId,
                         @RequestParam(value = "sort", required = false) String sort,
                         @RequestParam(value = "page", required = false, defaultValue = "1") Integer page) {
        String safeKeyword = keyword == null ? "" : keyword.trim();
        List<String> terms = searchService.parseTerms(safeKeyword);
        request.setAttribute("keyword", safeKeyword);
        request.setAttribute("terms", terms);
        request.setAttribute("categoryId", categoryId);
        request.setAttribute("sort", sort);
        request.setAttribute("swBlogPostCategories", categoryService.getSWBlogPostCategories());
        request.setAttribute("pageResult", searchService.search(terms, categoryId, sort, page));
        request.setAttribute("tooShort", !safeKeyword.isEmpty() && terms.isEmpty());
        request.setAttribute("highlightUtil", SearchHighlighter.class);
        return "search";
    }
}
