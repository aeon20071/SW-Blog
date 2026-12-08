/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.common.Constants;
import com.sw.blog.common.ServiceResultEnum;
import com.sw.blog.common.SWBlogPermission;
import com.sw.blog.common.SWBlogRole;
import com.sw.blog.dao.SWBlogUserMapper;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogAuditLogService;
import com.sw.blog.service.SWBlogPointsService;
import com.sw.blog.service.SWBlogUserService;
import com.sw.blog.util.PasswordUtil;
import com.sw.blog.util.SystemUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.List;

@Service
public class SWBlogUserServiceImpl implements SWBlogUserService {

    private static final String AUDIT_TARGET_USER = "user";

    @Autowired
    private SWBlogUserMapper swBlogUserMapper;

    @Autowired
    private SWBlogAuditLogService auditLogService;

    @Autowired
    private SWBlogPointsService pointsService;

    @Override
    public String register(String loginName, String password, String nickName) {
        if (swBlogUserMapper.selectByLoginName(loginName) != null) {
            return ServiceResultEnum.SAME_LOGIN_NAME_EXIST.getResult();
        }
        // 注册用户一律最低级会员；任何高等级角色只能由后台高等级账号授予
        SWBlogUser registerUser = new SWBlogUser();
        registerUser.setLoginName(loginName);
        registerUser.setNickName(nickName);
        registerUser.setUserRole(SWBlogRole.MEMBER.getCode());
        registerUser.setDeleted((byte) 0);
        registerUser.setHeadImgUrl("/images/avatar/default.png");
        registerUser.setIntroduce("这个人很懒，什么都没留下~");
        registerUser.setLocation("未知");
        registerUser.setGender("未知");
        registerUser.setPasswordMd5(PasswordUtil.hash(password));
        if (swBlogUserMapper.insertSelective(registerUser) > 0) {
            // v3.4.0 注册送初始积分，并即时补发基础勋章
            pointsService.addPoints(registerUser.getUserId(), SWBlogPointsService.POINTS_REGISTER);
            return ServiceResultEnum.SUCCESS.getResult();
        }
        return ServiceResultEnum.DB_ERROR.getResult();
    }

    @Override
    public String login(String loginName, String rawPassword, HttpSession httpSession) {
        SWBlogUser user = swBlogUserMapper.selectByLoginNameForAuth(loginName);
        if (user == null || !PasswordUtil.verify(rawPassword, user.getPasswordMd5())) {
            return ServiceResultEnum.LOGIN_ERROR.getResult();
        }
        if (user.isSoftDeleted()) {
            return "账号已被删除，无法登录";
        }
        if (user.isBanned()) {
            return "账号已被封禁，无法登录";
        }
        // 旧 MD5 账号登录成功即透明升级为 PBKDF2，用户无需改密
        if (PasswordUtil.needsUpgrade(user.getPasswordMd5())) {
            user.setPasswordMd5(PasswordUtil.hash(rawPassword));
            swBlogUserMapper.updateByPrimaryKeySelective(user);
        }
        if (httpSession != null) {
            // v3.4.0 每日首次登录 +1 积分（同一天重复登录不累加）
            java.util.Calendar today = java.util.Calendar.getInstance();
            today.set(java.util.Calendar.HOUR_OF_DAY, 0);
            today.set(java.util.Calendar.MINUTE, 0);
            today.set(java.util.Calendar.SECOND, 0);
            today.set(java.util.Calendar.MILLISECOND, 0);
            if (user.getLastLoginTime() == null || user.getLastLoginTime().before(today.getTime())) {
                pointsService.addPoints(user.getUserId(), SWBlogPointsService.POINTS_LOGIN);
                user.setUserPoints(user.getUserPoints() == null ? SWBlogPointsService.POINTS_LOGIN
                        : user.getUserPoints() + SWBlogPointsService.POINTS_LOGIN);
            }
            httpSession.setAttribute(Constants.USER_SESSION_KEY, user);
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
    public Boolean updateEmailNotify(SWBlogUser user, HttpSession httpSession) {
        if (user == null || user.getUserId() == null) {
            return false;
        }
        SWBlogUser fromDb = swBlogUserMapper.selectByPrimaryKey(user.getUserId());
        if (fromDb == null || fromDb.isBanned() || fromDb.isSoftDeleted()) {
            return false;
        }
        fromDb.setEmailNotify(user.getEmailNotify() != null && user.getEmailNotify() == 1 ? (byte) 1 : (byte) 0);
        if (swBlogUserMapper.updateByPrimaryKeySelective(fromDb) > 0) {
            httpSession.setAttribute(Constants.USER_SESSION_KEY, fromDb);
            return true;
        }
        return false;
    }

    @Override
    public Boolean updateUserHeadImg(SWBlogUser swBlogUser, HttpSession httpSession) {
        SWBlogUser userFromDB = swBlogUserMapper.selectByPrimaryKey(swBlogUser.getUserId());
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
    public List<SWBlogUser> getUsersByIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return swBlogUserMapper.selectByPrimaryKeys(userIds);
    }

    @Override
    public Boolean updatePassword(Long userId, String originalPassword, String newPassword) {
        SWBlogUser swBlogUser = swBlogUserMapper.selectByPrimaryKey(userId);
        if (swBlogUser != null && swBlogUser.getUserStatus().intValue() == 0) {
            if (PasswordUtil.verify(originalPassword, swBlogUser.getPasswordMd5())) {
                swBlogUser.setPasswordMd5(PasswordUtil.hash(newPassword));
                if (swBlogUserMapper.updateByPrimaryKeySelective(swBlogUser) > 0) {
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
    public boolean changeUserStatus(HttpSession session, Long userId, int status, String ip) {
        SWBlogUser operator = operatorOf(session, SWBlogPermission.USER_MANAGE);
        SWBlogUser target = operator == null ? null : swBlogUserMapper.selectByPrimaryKey(userId);
        if (target == null || target.isSoftDeleted() || !operator.canManage(target) || status < 0 || status > 2) {
            return false;
        }
        int updated = swBlogUserMapper.changeUserState(userId, status);
        if (updated > 0) {
            String statusLabel = status == 0 ? "正常" : (status == 1 ? "禁言" : "封禁");
            auditLogService.record(session, ip, "user_status", AUDIT_TARGET_USER, userId,
                    "将 " + target.getNickName() + " 的状态改为「" + statusLabel + "」");
        }
        return updated > 0;
    }

    @Override
    public boolean changeUserRole(HttpSession session, Long userId, Byte role, String ip) {
        SWBlogUser operator = operatorOf(session, SWBlogPermission.ROLE_ASSIGN);
        SWBlogUser target = operator == null ? null : swBlogUserMapper.selectByPrimaryKey(userId);
        if (target == null || target.isSoftDeleted() || !operator.canManage(target) || !SWBlogRole.isValidCode(role)) {
            return false;
        }
        SWBlogRole newRole = SWBlogRole.fromCode(role);
        SWBlogRole operatorRole = operator.getRole();
        // 等级严格低于自己；管理级角色（编辑/管理员）只有站长可授予
        if (!operatorRole.canManage(newRole)) {
            return false;
        }
        if (newRole.atLeast(SWBlogRole.EDITOR) && !operator.hasPermission(SWBlogPermission.ROLE_ASSIGN_STAFF)) {
            return false;
        }
        String oldRoleLabel = target.getRoleLabel();
        target.setUserRole(role);
        int updated = swBlogUserMapper.updateByPrimaryKeySelective(target);
        if (updated > 0) {
            auditLogService.record(session, ip, "role_change", AUDIT_TARGET_USER, userId,
                    "将 " + target.getNickName() + " 的角色由「" + oldRoleLabel
                            + "」改为「" + newRole.getLabel() + "」");
        }
        return updated > 0;
    }

    @Override
    public boolean delUser(HttpSession session, Long userId, String ip) {
        SWBlogUser operator = operatorOf(session, SWBlogPermission.USER_MANAGE);
        SWBlogUser target = operator == null ? null : swBlogUserMapper.selectByPrimaryKey(userId);
        if (target == null || target.isSoftDeleted() || !operator.canManage(target)) {
            return false;
        }
        int deleted = swBlogUserMapper.delUser(userId);
        if (deleted > 0) {
            auditLogService.record(session, ip, "user_delete", AUDIT_TARGET_USER, userId,
                    "软删除会员 " + target.getNickName() + "（关联数据保留）");
        }
        return deleted > 0;
    }

    @Override
    public List<SWBlogUser> getUserBySearch(String value) {
        return swBlogUserMapper.getUserBySearch(value);
    }

    private SWBlogUser operatorOf(HttpSession session, String permission) {
        if (session == null) {
            return null;
        }
        SWBlogUser operator = (SWBlogUser) session.getAttribute(Constants.USER_SESSION_KEY);
        return operator != null && operator.hasPermission(permission) ? operator : null;
    }
}
