package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogNotificationMapper;
import com.sw.blog.dao.SWBlogUserMapper;
import com.sw.blog.entity.SWBlogNotification;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogMailService;
import com.sw.blog.service.SWBlogNotificationService;
import com.sw.blog.service.SWBlogSiteConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SWBlogNotificationServiceImpl implements SWBlogNotificationService {

    @Autowired
    private SWBlogNotificationMapper notificationMapper;

    @Autowired
    private SWBlogUserMapper userMapper;

    @Autowired
    private SWBlogMailService mailService;

    @Autowired
    private SWBlogSiteConfigService siteConfigService;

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
        // v3.4.0 邮件兜底：站点开启 + 接收人自愿开启，才额外发一封邮件；失败不影响站内通知
        try {
            if (notification.getNotificationId() != null && mailService.isConfigured()) {
                SWBlogUser receiver = userMapper.selectByPrimaryKey(notification.getReceiverId());
                if (receiver != null && receiver.isEmailNotifyEnabled()
                        && receiver.getLoginName() != null && receiver.getLoginName().contains("@")) {
                    String siteName = siteConfigService.get("site_name", "SW-Blog");
                    mailService.sendNotification(receiver.getLoginName(),
                            siteName + " 站内通知", notification.getContent());
                    notificationMapper.markEmailSent(notification.getNotificationId());
                }
            }
        } catch (Exception ignored) {
            // 邮件是可选增强，异常一律吞掉
        }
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

    @Override
    public List<SWBlogNotification> pageForReceiver(Long receiverId, Integer archived,
                                                     int offset, int limit) {
        if (receiverId == null) {
            return java.util.Collections.emptyList();
        }
        if (offset < 0) { offset = 0; }
        if (limit <= 0 || limit > 50) { limit = 20; }
        return notificationMapper.pageForReceiver(receiverId, archived, offset, limit);
    }

    @Override
    public int countForReceiver(Long receiverId, Integer archived) {
        return receiverId == null ? 0 : notificationMapper.countForReceiver(receiverId, archived);
    }

    @Override
    public int setArchived(Long notificationId, Long receiverId, int archived) {
        if (notificationId == null || receiverId == null) {
            return 0;
        }
        return notificationMapper.setArchived(notificationId, receiverId, archived >= 1 ? 1 : 0);
    }

    @Override
    public int deleteOne(Long notificationId, Long receiverId) {
        if (notificationId == null || receiverId == null) {
            return 0;
        }
        return notificationMapper.deleteOne(notificationId, receiverId);
    }

    @Override
    public int deleteArchived(Long receiverId) {
        return receiverId == null ? 0 : notificationMapper.deleteArchived(receiverId);
    }
}
