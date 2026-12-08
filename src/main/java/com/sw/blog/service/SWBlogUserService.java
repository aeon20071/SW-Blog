/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogUser;

import javax.servlet.http.HttpSession;
import java.util.List;

public interface SWBlogUserService {

    /** 用户注册：一律最低级会员。 */
    String register(String loginName, String password, String nickName);

    /** 登录：接收明文密码（内部 PBKDF2 校验），封禁 / 软删除账号拒绝登录。 */
    String login(String loginName, String rawPassword, HttpSession httpSession);

    Boolean updateUserInfo(SWBlogUser swBlogUser, HttpSession httpSession);

    Boolean updateUserHeadImg(SWBlogUser swBlogUser, HttpSession httpSession);

    /** 更新邮件通知开关（v3.4.0）。 */
    Boolean updateEmailNotify(SWBlogUser user, HttpSession httpSession);

    SWBlogUser getUserById(Long userId);

    /** 批量按 id 查询用户（v3.4.0 关注列表用）。 */
    List<SWBlogUser> getUsersByIds(List<Long> userIds);

    Boolean updatePassword(Long userId, String originalPassword, String newPassword);

    List<SWBlogUser> getAllUser();

    /** 设置账号状态：0 正常 / 1 禁言 / 2 封禁，含角色与等级校验并写审计。 */
    boolean changeUserStatus(HttpSession session, Long userId, int status, String ip);

    /** 分配角色，含等级校验（只能分配低于自己的角色）并写审计。 */
    boolean changeUserRole(HttpSession session, Long userId, Byte role, String ip);

    /** 删除账号，含等级校验并写审计。 */
    boolean delUser(HttpSession session, Long userId, String ip);

    List<SWBlogUser> getUserBySearch(String value);
}
