package com.sw.blog.entity;

import java.util.Date;

/**
 * 站内通知（v2.8.0）：文章审核通过、帖子被评论、评论被回复。
 * type: post_approved / post_reply / comment_reply
 */
public class SWBlogNotification {

    private Long notificationId;

    /** 接收人（被通知的会员） */
    private Long receiverId;

    /** 触发人（系统通知为 0） */
    private Long senderId;

    /** post_approved / post_reply / comment_reply */
    private String type;

    private Long postId;

    private Long commentId;

    private String content;

    /** 是否已读：0-未读 1-已读 */
    private Integer readStatus;

    /** 归档标记（v3.4.0）：0-正常 1-已归档，不计未读 */
    private Integer archived;

    /** 是否已邮件兜底（v3.4.0）：0-否 1-是 */
    private Integer emailSent;

    private Date createTime;

    /* ---- 关联展示字段（非表字段） ---- */
    private String senderNickName;
    private String senderHeadImgUrl;
    private String postTitle;

    public Long getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(Long notificationId) {
        this.notificationId = notificationId;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getReadStatus() {
        return readStatus;
    }

    public void setReadStatus(Integer readStatus) {
        this.readStatus = readStatus;
    }

    public Integer getArchived() { return archived; }
    public void setArchived(Integer archived) { this.archived = archived; }
    public Integer getEmailSent() { return emailSent; }
    public void setEmailSent(Integer emailSent) { this.emailSent = emailSent; }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getSenderNickName() {
        return senderNickName;
    }

    public void setSenderNickName(String senderNickName) {
        this.senderNickName = senderNickName;
    }

    public String getSenderHeadImgUrl() {
        return senderHeadImgUrl;
    }

    public void setSenderHeadImgUrl(String senderHeadImgUrl) {
        this.senderHeadImgUrl = senderHeadImgUrl;
    }

    public String getPostTitle() {
        return postTitle;
    }

    public void setPostTitle(String postTitle) {
        this.postTitle = postTitle;
    }
}
