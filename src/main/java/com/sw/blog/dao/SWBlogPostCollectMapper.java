package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogPostCollect;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface SWBlogPostCollectMapper {
    int deleteByPrimaryKey(Long recordId);

    int insert(SWBlogPostCollect record);

    int insertSelective(SWBlogPostCollect record);

    SWBlogPostCollect selectByPrimaryKey(Long recordId);

    SWBlogPostCollect selectByUserIdAndPostId(@Param("userId") Long userId, @Param("postId") Long postId);

    List<SWBlogPostCollect> listByUserId(@Param("userId") Long userId);

    int updateByPrimaryKeySelective(SWBlogPostCollect record);

    int updateByPrimaryKey(SWBlogPostCollect record);
}