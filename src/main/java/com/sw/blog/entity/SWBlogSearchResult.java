/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.entity;

import java.util.Date;

/** v3.6.0 P0 搜索结果条目（标题/摘要已转义并高亮，模板用 th:utext 输出） */
public class SWBlogSearchResult {
    private Long postId;
    private Long publishUserId;
    private String postTitle;
    private String postSummary;
    private String postCategoryName;
    private String nickName;
    private String headImgUrl;
    private Long postViews;
    private Long postComments;
    private Date createTime;

    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }
    public Long getPublishUserId() { return publishUserId; }
    public void setPublishUserId(Long publishUserId) { this.publishUserId = publishUserId; }
    public String getPostTitle() { return postTitle; }
    public void setPostTitle(String postTitle) { this.postTitle = postTitle; }
    public String getPostSummary() { return postSummary; }
    public void setPostSummary(String postSummary) { this.postSummary = postSummary; }
    public String getPostCategoryName() { return postCategoryName; }
    public void setPostCategoryName(String postCategoryName) { this.postCategoryName = postCategoryName; }
    public String getNickName() { return nickName; }
    public void setNickName(String nickName) { this.nickName = nickName; }
    public String getHeadImgUrl() { return headImgUrl; }
    public void setHeadImgUrl(String headImgUrl) { this.headImgUrl = headImgUrl; }
    public Long getPostViews() { return postViews; }
    public void setPostViews(Long postViews) { this.postViews = postViews; }
    public Long getPostComments() { return postComments; }
    public void setPostComments(Long postComments) { this.postComments = postComments; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
}
