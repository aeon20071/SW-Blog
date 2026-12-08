package com.sw.blog.entity;

import com.sw.blog.common.SWBlogLevel;
import com.sw.blog.common.SWBlogPermission;
import com.sw.blog.common.SWBlogRole;
import com.sw.blog.common.SWBlogRolePermissions;

import java.util.Date;

/**
 * 论坛用户-实体类
 */
public class SWBlogUser {
    private Long userId;

    private String loginName;

    private String passwordMd5;

    private String nickName;

    private String headImgUrl;

    private String gender;

    private String location;

    private String introduce;

    private Byte userStatus;

    /** 角色（v3.0.0）：0=会员 1=认证作者 2=编辑 3=管理员 4=站长 */
    private Byte userRole;

    /** 社区积分（v3.4.0）：发帖/评论/点赞/登录累计 */
    private Integer userPoints;

    /** 站内通知是否同时发邮件（v3.4.0）：0=否 1=是 */
    private Byte emailNotify;

    /** 软删除标记（v3.1.0）：0=正常 1=已删除，保留关联数据 */
    private Byte deleted;

    private Date lastLoginTime;

    private Date createTime;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getLoginName() {
        return loginName;
    }

    public void setLoginName(String loginName) {
        this.loginName = loginName == null ? null : loginName.trim();
    }

    public String getPasswordMd5() {
        return passwordMd5;
    }

    public void setPasswordMd5(String passwordMd5) {
        this.passwordMd5 = passwordMd5 == null ? null : passwordMd5.trim();
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName == null ? null : nickName.trim();
    }

    public String getHeadImgUrl() {
        return headImgUrl;
    }

    public void setHeadImgUrl(String headImgUrl) {
        this.headImgUrl = headImgUrl == null ? null : headImgUrl.trim();
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender == null ? null : gender.trim();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location == null ? null : location.trim();
    }

    public String getIntroduce() {
        return introduce;
    }

    public void setIntroduce(String introduce) {
        this.introduce = introduce == null ? null : introduce.trim();
    }

    public Byte getUserStatus() {
        return userStatus;
    }

    public void setUserStatus(Byte userStatus) {
        this.userStatus = userStatus;
    }

    public Byte getUserRole() {
        return userRole;
    }

    public void setUserRole(Byte userRole) {
        this.userRole = userRole;
    }

    public Integer getUserPoints() {
        return userPoints;
    }

    public void setUserPoints(Integer userPoints) {
        this.userPoints = userPoints;
    }

    public Byte getEmailNotify() {
        return emailNotify;
    }

    public void setEmailNotify(Byte emailNotify) {
        this.emailNotify = emailNotify;
    }

    /** 社区等级：按积分换算，1-6 级，与权限角色相互独立。 */
    public int getLevel() {
        return SWBlogLevel.fromPoints(userPoints);
    }

    /** 当前等级的名称。 */
    public String getLevelLabel() {
        return SWBlogLevel.labelOf(getLevel());
    }

    /** 升级到下一级还差多少积分；已满级返回 0。 */
    public int getPointsToNextLevel() {
        return SWBlogLevel.pointsToNext(userPoints);
    }

    /** 是否开启邮件通知兜底。 */
    public boolean isEmailNotifyEnabled() {
        return emailNotify != null && emailNotify.intValue() == 1;
    }

    public Byte getDeleted() {
        return deleted;
    }

    public void setDeleted(Byte deleted) {
        this.deleted = deleted;
    }

    /** 是否已软删除：删除账号不能登录，但其历史文章仍可展示作者信息。 */
    public boolean isSoftDeleted() {
        return deleted != null && deleted.intValue() == 1;
    }

    /** 当前账号的角色对象；空值/未知值按最低级会员处理。 */
    public SWBlogRole getRole() {
        return SWBlogRole.fromCode(userRole);
    }

    /** 角色中文名，供模板与审计展示。 */
    public String getRoleLabel() {
        return getRole().getLabel();
    }

    /** 是否拥有某项能力，业务判断统一走这里。 */
    public boolean hasPermission(String permission) {
        return SWBlogRolePermissions.allows(getRole(), permission);
    }

    /** 是否可进入管理后台（编辑及以上）。 */
    public boolean canEnterAdmin() {
        return hasPermission(SWBlogPermission.BACKEND_ACCESS) && !isBanned();
    }

    /** 兼容旧调用的「管理级账号」判断：管理员与站长都算管理级。 */
    public boolean isAdmin() {
        return getRole().atLeast(SWBlogRole.ADMIN);
    }

    /** 是否封禁：封禁账号不能登录，也不能被自动登录恢复。 */
    public boolean isBanned() {
        return userStatus != null && userStatus.intValue() == 2;
    }

    /** 是否禁言：禁言账号可登录浏览，但不能发帖、评论。 */
    public boolean isMuted() {
        return userStatus != null && userStatus.intValue() == 1;
    }

    /** 等级严格高于目标账号才可以管理对方；不允许操作自己。 */
    public boolean canManage(SWBlogUser target) {
        return target != null && target.getUserId() != null
                && !target.getUserId().equals(this.userId)
                && getRole().canManage(target.getRole());
    }

    public Date getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(Date lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", userId=").append(userId);
        sb.append(", loginName=").append(loginName);
        sb.append(", passwordMd5=").append(passwordMd5);
        sb.append(", nickName=").append(nickName);
        sb.append(", headImgUrl=").append(headImgUrl);
        sb.append(", gender=").append(gender);
        sb.append(", location=").append(location);
        sb.append(", introduce=").append(introduce);
        sb.append(", userStatus=").append(userStatus);
        sb.append(", userRole=").append(userRole);
        sb.append(", userPoints=").append(userPoints);
        sb.append(", emailNotify=").append(emailNotify);
        sb.append(", deleted=").append(deleted);
        sb.append(", lastLoginTime=").append(lastLoginTime);
        sb.append(", createTime=").append(createTime);
        sb.append("]");
        return sb.toString();
    }
}