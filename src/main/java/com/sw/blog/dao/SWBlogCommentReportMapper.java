/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogCommentReport;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SWBlogCommentReportMapper {
    int insertSelective(SWBlogCommentReport record);

    /** 同一用户对同一评论只能举报一次，返回是否已举报 */
    SWBlogCommentReport selectByUserAndComment(@Param("commentId") Long commentId, @Param("reporterId") Long reporterId);

    List<SWBlogCommentReport> findByStatus(@Param("status") Byte status, @Param("limit") Integer limit);

    SWBlogCommentReport selectById(@Param("reportId") Long reportId);

    int updateStatus(@Param("reportId") Long reportId, @Param("status") Byte status);

    int countPending();

    /** 举报处理动作：把评论置为垃圾（软删） */
    int markCommentSpam(@Param("commentId") Long commentId);
}
