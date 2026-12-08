/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.common;

import java.util.ArrayList;
import java.util.List;

/**
 * 账号角色等级（v3.0.0）。
 *
 * <p>登录账号五级，外加未登录游客构成六级访问层：
 * 会员 0 → 认证作者 1 → 编辑 2 → 管理员 3 → 站长 4。
 * 等级只决定「能管理谁」与默认权限集合，具体动作统一通过
 * {@link SWBlogRolePermissions} 的权限点判断。</p>
 */
public enum SWBlogRole {
    MEMBER((byte) 0, "会员"),
    AUTHOR((byte) 1, "认证作者"),
    EDITOR((byte) 2, "编辑"),
    ADMIN((byte) 3, "管理员"),
    WEBMASTER((byte) 4, "站长");

    private final byte code;
    private final String label;

    SWBlogRole(byte code, String label) {
        this.code = code;
        this.label = label;
    }

    public byte getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    /** 数据库值转角色，未知或空值一律按最低级会员处理（安全默认）。 */
    public static SWBlogRole fromCode(Byte code) {
        if (code == null) {
            return MEMBER;
        }
        for (SWBlogRole role : values()) {
            if (role.code == code.byteValue()) {
                return role;
            }
        }
        return MEMBER;
    }

    public static boolean isValidCode(Byte code) {
        if (code == null) {
            return false;
        }
        for (SWBlogRole role : values()) {
            if (role.code == code.byteValue()) {
                return true;
            }
        }
        return false;
    }

    /** 当前等级是否不低于目标等级。 */
    public boolean atLeast(SWBlogRole other) {
        return other != null && this.code >= other.code;
    }

    /** 只能管理等级严格低于自己的账号；同级与更高级不可操作。 */
    public boolean canManage(SWBlogRole other) {
        return other != null && this.code > other.code;
    }

    /** 当前账号可授予的角色列表：管理员只能给会员/作者，站长可给到管理员。 */
    public List<SWBlogRole> assignableRoles() {
        List<SWBlogRole> roles = new ArrayList<>();
        if (this == WEBMASTER) {
            roles.add(MEMBER);
            roles.add(AUTHOR);
            roles.add(EDITOR);
            roles.add(ADMIN);
        } else if (this == ADMIN) {
            roles.add(MEMBER);
            roles.add(AUTHOR);
        }
        return roles;
    }
}
