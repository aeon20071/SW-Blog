/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.common.Constants;
import com.sw.blog.common.ServiceResultEnum;
import com.sw.blog.dao.SWBlogUserMapper;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogUserService;
import com.sw.blog.util.MD5Util;
import com.sw.blog.util.SystemUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.List;

@Service
public class SWBlogUserServiceImpl implements SWBlogUserService {

    @Autowired
    private SWBlogUserMapper swBlogUserMapper;

    @Override
    public String register(String loginName, String password, String nickName) {
        if (swBlogUserMapper.selectByLoginName(loginName) != null) {
            return ServiceResultEnum.SAME_LOGIN_NAME_EXIST.getResult();
        }
        //注册用户（一律为普通会员，管理员角色只能由数据库授予）
        SWBlogUser registerUser = new SWBlogUser();
        registerUser.setLoginName(loginName);
        registerUser.setNickName(nickName);
        registerUser.setUserRole((byte) 0);
        //默认头像
        registerUser.setHeadImgUrl("/images/avatar/default.png");
        //默认介绍
        registerUser.setIntroduce("这个人很懒，什么都没留下~");
        //居住地
        registerUser.setLocation("未知");
        registerUser.setGender("未知");
        String passwordMD5 = MD5Util.MD5Encode(password, "UTF-8");
        registerUser.setPasswordMd5(passwordMD5);
        if (swBlogUserMapper.insertSelective(registerUser) > 0) {
            return ServiceResultEnum.SUCCESS.getResult();
        }
        return ServiceResultEnum.DB_ERROR.getResult();
    }

    @Override
    public String login(String loginName, String passwordMD5, HttpSession httpSession) {
        SWBlogUser user = swBlogUserMapper.selectByLoginNameAndPasswd(loginName, passwordMD5);
        if (user != null && httpSession != null) {
            httpSession.setAttribute(Constants.USER_SESSION_KEY, user);
            //修改最近登录时间
            user.setLastLoginTime(new Date());
            swBlogUserMapper.updateByPrimaryKeySelective(user);
            return ServiceResultEnum.SUCCESS.getResult();
        }
        return ServiceResultEnum.LOGIN_ERROR.getResult();
    }

    @Override
    public Boolean updateUserInfo(SWBlogUser swBlogUser, HttpSession httpSession) {
        SWBlogUser userTemp = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        SWBlogUser userFromDB = swBlogUserMapper.selectByPrimaryKey(userTemp.getUserId());
        //当前用户非空且状态正常才可以进行更改
        if (userFromDB != null && userFromDB.getUserStatus().intValue() == 0) {
            userFromDB.setIntroduce(SystemUtil.cleanString(swBlogUser.getIntroduce()));
            userFromDB.setLocation(SystemUtil.cleanString(swBlogUser.getLocation()));
            userFromDB.setGender(SystemUtil.cleanString(swBlogUser.getGender()));
            userFromDB.setNickName(SystemUtil.cleanString(swBlogUser.getNickName()));
            if (swBlogUserMapper.updateByPrimaryKeySelective(userFromDB) > 0) {
                httpSession.setAttribute(Constants.USER_SESSION_KEY, userFromDB);
                return true;
            }
        }
        return false;
    }

    @Override
    public Boolean updateUserHeadImg(SWBlogUser swBlogUser, HttpSession httpSession) {
        SWBlogUser userFromDB = swBlogUserMapper.selectByPrimaryKey(swBlogUser.getUserId());
        //当前用户非空且状态正常才可以进行更改
        if (userFromDB != null && userFromDB.getUserStatus().intValue() == 0) {
            userFromDB.setHeadImgUrl(swBlogUser.getHeadImgUrl());
            if (swBlogUserMapper.updateByPrimaryKeySelective(userFromDB) > 0) {
                httpSession.setAttribute(Constants.USER_SESSION_KEY, userFromDB);
                return true;
            }
        }
        return false;
    }

    @Override
    public SWBlogUser getUserById(Long userId) {
        return swBlogUserMapper.selectByPrimaryKey(userId);
    }

    @Override
    public Boolean updatePassword(Long userId, String originalPassword, String newPassword) {
        SWBlogUser swBlogUser = swBlogUserMapper.selectByPrimaryKey(userId);
        //当前用户非空且状态正常才可以进行更改
        if (swBlogUser != null && swBlogUser.getUserStatus().intValue() == 0) {
            String originalPasswordMd5 = MD5Util.MD5Encode(originalPassword, "UTF-8");
            String newPasswordMd5 = MD5Util.MD5Encode(newPassword, "UTF-8");
            //比较原密码是否正确
            if (originalPasswordMd5.equals(swBlogUser.getPasswordMd5())) {
                //设置新密码并修改
                swBlogUser.setPasswordMd5(newPasswordMd5);
                if (swBlogUserMapper.updateByPrimaryKeySelective(swBlogUser) > 0) {
                    //修改成功则返回true
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public List<SWBlogUser> getAllUser() {
        return swBlogUserMapper.getAllUser();
    }

    @Override
    public int changeUserState(Long userId) {
        SWBlogUser swBlogUser = swBlogUserMapper.selectByPrimaryKey(userId);
        // 管理员账号不允许被禁言，避免后台管理权限被误操作锁死
        if (swBlogUser == null || swBlogUser.isAdmin()) {
            return 0;
        }
        Byte userStatus = swBlogUser.getUserStatus();
        int i = userStatus.intValue();
        int pojo;
        if (i==0){
            pojo=1;
        }else {
            pojo=0;
        }
        swBlogUserMapper.changeUserState(userId,pojo);
        return 0;
    }

    @Override
    public int delUser(Long userId) {
        SWBlogUser swBlogUser = swBlogUserMapper.selectByPrimaryKey(userId);
        // 管理员账号不允许被删除
        if (swBlogUser == null || swBlogUser.isAdmin()) {
            return 0;
        }
        return swBlogUserMapper.delUser(userId);
    }

    @Override
    public List<SWBlogUser> getUserBySearch(String value) {
        return swBlogUserMapper.getUserBySearch(value);
    }
}
