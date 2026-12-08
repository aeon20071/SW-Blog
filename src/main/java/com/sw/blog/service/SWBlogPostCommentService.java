/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogPostComment;
import com.sw.blog.entity.RecentCommentListEntity;
import com.sw.blog.util.PageQueryUtil;
import com.sw.blog.util.PageResult;

import java.util.List;

public interface SWBlogPostCommentService {

    /**
     * 增加一条回复
     *
     * @param postComment
     * @return
     */
    Boolean addPostComment(SWBlogPostComment postComment);

    /**
     * 删除一条回复
     *
     * @param commentId
     * @param userId
     * @return
     */
    Boolean delPostComment(Long commentId, Long userId);

    /**
     * 详情页评论列表
     *
     * @param postId
     * @param commentPage
     * @return
     */
    PageResult getCommentsByPostId(Long postId, int commentPage);

    /** v3.7.0 P1：评论排序（new 最新 / hot 按点赞数） */
    PageResult getCommentsByPostId(Long postId, int commentPage, String sort);

    /**
     * 个人中心-最近评论列表
     *
     * @param userId
     * @return
     */
    List<RecentCommentListEntity> getRecentCommentListByUserId(Long userId);

    int getNumComment();

    /** v3.2.0 作者编辑自己的评论 */
    Boolean editComment(Long commentId, Long userId, String newBody);

    /** v3.2.0 后台按状态查评论 */
    List<SWBlogPostComment> findCommentsForAdmin(Byte status, Integer start, Integer limit);

    int countCommentsForAdmin(Byte status);

    /** v3.2.0 审核：status 1通过 2垃圾 */
    boolean updateCommentStatus(Long commentId, Byte status);

    int countPending();
}
