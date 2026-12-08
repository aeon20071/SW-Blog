/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogSubscriber;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/** 邮件订阅数据访问（v3.7.0 P1）。 */
@Repository
public interface SWBlogSubscriberMapper {

    int insert(SWBlogSubscriber subscriber);

    SWBlogSubscriber selectByEmail(@Param("email") String email);

    SWBlogSubscriber selectByToken(@Param("token") String token);

    /** status 0待确认 1已订阅 2已退订 */
    int updateStatus(@Param("email") String email, @Param("status") byte status, @Param("confirm") boolean confirm);

    /** 重新订阅时刷新令牌 */
    int updateToken(@Param("email") String email, @Param("token") String token);

    /** 所有已确认订阅的邮箱 */
    List<String> findActiveEmails();

    int countActive();
}
