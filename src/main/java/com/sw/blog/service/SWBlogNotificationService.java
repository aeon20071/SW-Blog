package com.sw.blog.service;

import com.sw.blog.entity.SWBlogNotification;

import java.util.List;

public interface SWBlogNotificationService {

    /** 文章审核通过 */
    String TYPE_POST_APPROVED = "post_approved";
    /** 有人评论了我的帖子 */
    String TYPE_POST_REPLY = "post_reply";
    /** 有人回复了我的评论 */
    String TYPE_COMMENT_REPLY = "comment_reply";

    /** 写入一条通知；接收人为空或与触发人相同（自己通知自己）时忽略 */
    void notify(SWBlogNotification notification);

    long countUnread(Long receiverId);

    List<SWBlogNotification> listForReceiver(Long receiverId, int limit);

    int markAllRead(Long receiverId);

    int markRead(Long notificationId, Long receiverId);
}
