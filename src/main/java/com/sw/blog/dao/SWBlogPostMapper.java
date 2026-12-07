package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogTitle;
import com.sw.blog.util.PageQueryUtil;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface SWBlogPostMapper {
    int deleteByPrimaryKey(Long postId);

    int insert(SWBlogPost record);

    int insertSelective(SWBlogPost record);

    SWBlogPost selectByPrimaryKey(Long postId);

    /** 不限审核状态取帖子（审核流转前判断旧状态用） */
    SWBlogPost selectByIdAnyStatus(Long postId);

    List<SWBlogPost> selectByPrimaryKeys(@Param("postIds")List<Long> postIds);

    int updateByPrimaryKeySelective(SWBlogPost record);

    int updateByPrimaryKeyWithBLOBs(SWBlogPost record);

    int updateByPrimaryKey(SWBlogPost record);

    int getTotalSWBlogPosts(PageQueryUtil pageUtil);

    List<SWBlogPost> findSWBlogPostList(PageQueryUtil pageUtil);

    List<SWBlogPost> getHotTopicSWBlogPostList();

    List<SWBlogPost> getSWBlogPostList(@Param("userId") Long userId,@Param("period") String period);

    List<SWBlogPost> getAllPost();

    int changePostState(@Param("state") int state,@Param("postId") Long post_id);

    int addtitle(SWBlogTitle title);

    int deltitle(@Param("tid") Integer tid);

    List<SWBlogTitle> getAllTitle();
}