package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogPostComment;
import com.sw.blog.util.PageQueryUtil;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface SWBlogPostCommentMapper {
    int deleteByPrimaryKey(Long commentId);

    int insert(SWBlogPostComment record);

    int insertSelective(SWBlogPostComment record);

    SWBlogPostComment selectByPrimaryKey(Long commentId);

    int updateByPrimaryKeySelective(SWBlogPostComment record);

    int updateByPrimaryKey(SWBlogPostComment record);

    int getTotalComments(PageQueryUtil pageUtil);

    List<SWBlogPostComment> findCommentList(PageQueryUtil pageUtil);

    List<SWBlogPostComment> getRecentCommentListByUserId(@Param("userId") Long userId);

    int getNumComment();
}