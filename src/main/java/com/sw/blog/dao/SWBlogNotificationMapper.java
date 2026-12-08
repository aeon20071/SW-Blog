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

    /** v3.4.0 分页与归档 */
    List<SWBlogNotification> pageForReceiver(@Param("receiverId") Long receiverId,
                                             @Param("archived") Integer archived,
                                             @Param("offset") int offset,
                                             @Param("limit") int limit);

    int countForReceiver(@Param("receiverId") Long receiverId, @Param("archived") Integer archived);

    int markAllRead(@Param("receiverId") Long receiverId);

    int markRead(@Param("notificationId") Long notificationId,
                 @Param("receiverId") Long receiverId);

    int setArchived(@Param("notificationId") Long notificationId,
                    @Param("receiverId") Long receiverId,
                    @Param("archived") int archived);

    int deleteOne(@Param("notificationId") Long notificationId, @Param("receiverId") Long receiverId);

    int deleteArchived(@Param("receiverId") Long receiverId);

    /** 邮件兜底发送成功后打标记，避免重复发信。 */
    int markEmailSent(@Param("notificationId") Long notificationId);
}
