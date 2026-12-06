package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogPostCategory;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface SWBlogPostCategoryMapper {
    int deleteByPrimaryKey(Integer categoryId);

    int insert(SWBlogPostCategory record);

    int insertSelective(SWBlogPostCategory record);

    SWBlogPostCategory selectByPrimaryKey(Integer categoryId);

    int updateByPrimaryKeySelective(SWBlogPostCategory record);

    int updateByPrimaryKey(SWBlogPostCategory record);

    List<SWBlogPostCategory> getSWBlogPostCategories();
}