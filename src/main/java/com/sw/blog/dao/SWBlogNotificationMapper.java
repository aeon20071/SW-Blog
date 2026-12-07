package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogNotification;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SWBlogNotificationMapper {

    int insertSelective(SWBlogNotification record);

    long countUnread(@Param("receiverId") Long receiverId);

    List<SWBlogNotification> listForReceiver(@Param("receiverId") Long receiverId,
                                             @Param("limit") int limit);

    int markAllRead(@Param("receiverId") Long receiverId);

    int markRead(@Param("notificationId") Long notificationId,
                 @Param("receiverId") Long receiverId);
}
