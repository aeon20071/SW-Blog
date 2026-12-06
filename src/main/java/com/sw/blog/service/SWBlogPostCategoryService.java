/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogPostCategory;

import java.util.List;

public interface SWBlogPostCategoryService {
    /**
     * 获取分类列表
     *
     * @return
     */
    List<SWBlogPostCategory> getSWBlogPostCategories();

    SWBlogPostCategory selectById(Integer categoryId);
}
