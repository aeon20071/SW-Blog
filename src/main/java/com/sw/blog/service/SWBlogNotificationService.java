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
    /** v3.4.0 有人关注了我 */
    String TYPE_FOLLOW = "follow";

    /** 写入一条通知；接收人为空或与触发人相同（自己通知自己）时忽略 */
    void notify(SWBlogNotification notification);

    long countUnread(Long receiverId);

    List<SWBlogNotification> listForReceiver(Long receiverId, int limit);

    /** v3.4.0 分页列表：archived 0=正常 1=归档，null=全部。 */
    List<SWBlogNotification> pageForReceiver(Long receiverId, Integer archived, int offset, int limit);

    int countForReceiver(Long receiverId, Integer archived);

    int markAllRead(Long receiverId);

    int markRead(Long notificationId, Long receiverId);

    /** v3.4.0 归档 / 反归档，仅能操作自己的通知。 */
    int setArchived(Long notificationId, Long receiverId, int archived);

    /** v3.4.0 删除单条 / 清空已归档，仅能操作自己的通知。 */
    int deleteOne(Long notificationId, Long receiverId);

    int deleteArchived(Long receiverId);
}
