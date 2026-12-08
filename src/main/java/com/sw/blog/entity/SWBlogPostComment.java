package com.sw.blog.entity;

import java.util.Date;

/**
 * 评论-实体类
 */
public class SWBlogPostComment {
    private Long commentId;

    private Long postId;

    private Long commentUserId;

    private String commentBody;

    private Long parentCommentUserId;

    /** v3.2.0 父评论id，支持楼中楼多层 */
    private Long parentCommentId;

    private Date commentCreateTime;

    private Byte isDeleted;

    /** v3.2.0 0待审 1通过 2垃圾 */
    private Byte commentStatus;

    /** v3.2.0 最后编辑时间 */
    private Date editTime;

    /** v3.7.0 P1：@提及用户id，逗号分隔 */
    private String mentionUserIds;

    /** v3.7.0 P1：0正常 1折叠 */
    private Byte folded;

    public Long getCommentId() {
        return commentId;
    }

    public void setCommentId(Long commentId) {
        this.commentId = commentId;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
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
        this.commentBody = commentBody == null ? null : commentBody.trim();
    }

    public Long getParentCommentUserId() {
        return parentCommentUserId;
    }

    public void setParentCommentUserId(Long parentCommentUserId) {
        this.parentCommentUserId = parentCommentUserId;
    }

    public Long getParentCommentId() {
        return parentCommentId;
    }

    public void setParentCommentId(Long parentCommentId) {
        this.parentCommentId = parentCommentId;
    }

    public Byte getCommentStatus() {
        return commentStatus;
    }

    public void setCommentStatus(Byte commentStatus) {
        this.commentStatus = commentStatus;
    }

    public Date getEditTime() {
        return editTime;
    }

    public void setEditTime(Date editTime) {
        this.editTime = editTime;
    }

    public Date getCommentCreateTime() {
        return commentCreateTime;
    }

    public void setCommentCreateTime(Date commentCreateTime) {
        this.commentCreateTime = commentCreateTime;
    }

    public String getMentionUserIds() {
        return mentionUserIds;
    }

    public void setMentionUserIds(String mentionUserIds) {
        this.mentionUserIds = mentionUserIds;
    }

    public Byte getFolded() {
        return folded;
    }

    public void setFolded(Byte folded) {
        this.folded = folded;
    }

    public Byte getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Byte isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", commentId=").append(commentId);
        sb.append(", postId=").append(postId);
        sb.append(", commentUserId=").append(commentUserId);
        sb.append(", commentBody=").append(commentBody);
        sb.append(", parentCommentUserId=").append(parentCommentUserId);
        sb.append(", commentCreateTime=").append(commentCreateTime);
        sb.append(", isDeleted=").append(isDeleted);
        sb.append("]");
        return sb.toString();
    }
}