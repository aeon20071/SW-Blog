package com.sw.blog.entity;

import java.util.Date;

/**
 * 评论列表-实体类
 * 页面展示时需要的字段与评论实体类不同，因此新增了这个类
 */
public class SWBlogCommentListEntity {

    private Long commentId;

    private Long postId;

    private Long commentUserId;

    private String commentBody;

    private Long parentCommentUserId;

    private Date commentCreateTime;

    private String nickName;

    private String headImgUrl;

    /** v2.0.0 评论点赞数 */
    private Long likeCount = 0L;

    /** v2.0.0 当前登录用户是否已给这条评论点赞 */
    private Boolean currentUserLiked = false;

    /** v2.0.0 被回复者昵称（楼层回复展示） */
    private String replyToNickName;

    /** v3.7.0 P1：@提及昵称（逗号分隔，展示用） */
    private String mentionNames;

    /** v3.7.0 P1：是否折叠（低赞自动折叠） */
    private Boolean folded = false;

    public Long getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Long likeCount) {
        this.likeCount = likeCount;
    }

    public Boolean getCurrentUserLiked() {
        return currentUserLiked;
    }

    public void setCurrentUserLiked(Boolean currentUserLiked) {
        this.currentUserLiked = currentUserLiked;
    }

    public String getReplyToNickName() {
        return replyToNickName;
    }

    public void setReplyToNickName(String replyToNickName) {
        this.replyToNickName = replyToNickName;
    }

    public String getMentionNames() {
        return mentionNames;
    }

    public void setMentionNames(String mentionNames) {
        this.mentionNames = mentionNames;
    }

    public Boolean getFolded() {
        return folded;
    }

    public void setFolded(Boolean folded) {
        this.folded = folded;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public Long getCommentId() {
        return commentId;
    }

    public void setCommentId(Long commentId) {
        this.commentId = commentId;
    }

    public Long getCommentUserId() {
        return commentUserId;
    }

    public void setCommentUserId(Long commentUserId) {
        this.commentUserId = commentUserId;
    }

    public String getCommentBody() {
        return commentBody;
    }

    public void setCommentBody(String commentBody) {
        this.commentBody = commentBody;
    }

    public Long getParentCommentUserId() {
        return parentCommentUserId;
    }

    public void setParentCommentUserId(Long parentCommentUserId) {
        this.parentCommentUserId = parentCommentUserId;
    }

    public Date getCommentCreateTime() {
        return commentCreateTime;
    }

    public void setCommentCreateTime(Date commentCreateTime) {
        this.commentCreateTime = commentCreateTime;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getHeadImgUrl() {
        return headImgUrl;
    }

    public void setHeadImgUrl(String headImgUrl) {
        this.headImgUrl = headImgUrl;
    }
}