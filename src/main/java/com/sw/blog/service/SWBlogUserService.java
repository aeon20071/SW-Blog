/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.Admin;
import com.sw.blog.entity.SWBlogUser;

import javax.servlet.http.HttpSession;
import java.util.List;

public interface SWBlogUserService {

    /**
     * 用户注册
     *
     * @param loginName
     * @param password
     * @return
     */
    String register(String loginName, String password, String nickName);

    /**
     * 登录
     *
     * @param loginName
     * @param passwordMD5
     * @param httpSession
     * @return
     */
    String login(String loginName, String passwordMD5, HttpSession httpSession);

    /**
     * 修改用户信息
     *
     * @param swBlogUser
     * @param httpSession
     * @return
     */
    Boolean updateUserInfo(SWBlogUser swBlogUser, HttpSession httpSession);

    /**
     * 修改用户头像
     *
     * @param swBlogUser
     * @return
     */
    Boolean updateUserHeadImg(SWBlogUser swBlogUser, HttpSession httpSession);

    /**
     * 获取用户详情
     *
     * @param userId
     * @return
     */
    SWBlogUser getUserById(Long userId);

    /**
     * 修改密码
     *
     * @param userId
     * @param originalPassword
     * @param newPassword
     * @return
     */
    Boolean updatePassword(Long userId, String originalPassword, String newPassword);


    Admin getAdmin(String aname);

    List<SWBlogUser> getAllUser();

    int changeUserState(Long userId);

    int delUser(Long userId);

    List<SWBlogUser> getUserBySearch(String value);

}
