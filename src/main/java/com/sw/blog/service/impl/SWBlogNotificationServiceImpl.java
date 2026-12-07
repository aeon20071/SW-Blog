package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogNotificationMapper;
import com.sw.blog.entity.SWBlogNotification;
import com.sw.blog.service.SWBlogNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SWBlogNotificationServiceImpl implements SWBlogNotificationService {

    @Autowired
    private SWBlogNotificationMapper notificationMapper;

    @Override
    public void notify(SWBlogNotification notification) {
        if (notification == null || notification.getReceiverId() == null || notification.getReceiverId() <= 0) {
            return;
        }
        // 不发「自己通知自己」；系统通知 senderId 为 0，不受此限
        if (notification.getSenderId() != null && notification.getSenderId() > 0
                && notification.getReceiverId().equals(notification.getSenderId())) {
            return;
        }
        if (!StringUtils.hasLength(notification.getType())) {
            return;
        }
        if (notification.getSenderId() == null) {
            notification.setSenderId(0L);
        }
        if (notification.getPostId() == null) {
            notification.setPostId(0L);
        }
        if (notification.getCommentId() == null) {
            notification.setCommentId(0L);
        }
        notificationMapper.insertSelective(notification);
    }

    @Override
    public long countUnread(Long receiverId) {
        if (receiverId == null) {
            return 0;
        }
        return notificationMapper.countUnread(receiverId);
    }

    @Override
    public List<SWBlogNotification> listForReceiver(Long receiverId, int limit) {
        if (receiverId == null) {
            return java.util.Collections.emptyList();
        }
        if (limit <= 0 || limit > 50) {
            limit = 20;
        }
        return notificationMapper.listForReceiver(receiverId, limit);
    }

    @Override
    public int markAllRead(Long receiverId) {
        if (receiverId == null) {
            return 0;
        }
        return notificationMapper.markAllRead(receiverId);
    }

    @Override
    public int markRead(Long notificationId, Long receiverId) {
        if (notificationId == null || receiverId == null) {
            return 0;
        }
        return notificationMapper.markRead(notificationId, receiverId);
    }
}
