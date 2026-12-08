package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogPostCategoryMapper;
import com.sw.blog.entity.SWBlogPostCategory;
import com.sw.blog.service.SWBlogPostCategoryService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SWBlogPostCategoryServiceImpl implements SWBlogPostCategoryService {

    @Autowired
    private SWBlogPostCategoryMapper swBlogPostCategoryMapper;

    @Override
    @Cacheable(cacheNames = "blogCategories", key = "'all'")
    public List<SWBlogPostCategory> getSWBlogPostCategories() {
        return swBlogPostCategoryMapper.getSWBlogPostCategories();
    }

    @Override
    public SWBlogPostCategory selectById(Integer categoryId) {
        return swBlogPostCategoryMapper.selectByPrimaryKey(categoryId);
    }
}
