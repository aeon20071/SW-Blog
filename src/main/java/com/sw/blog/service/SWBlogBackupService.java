/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import com.sw.blog.entity.SWBlogSnapshot;

import java.util.List;

/** 数据备份与恢复（v3.4.0 P2，v3.6.0 P0 增加快照回滚） */
public interface SWBlogBackupService {

    /** 列出可备份的业务表。 */
    List<String> listTables();

    /** 生成可直接用 mysql 客户端执行的 SQL 脚本（含建表语句与 INSERT 数据）。 */
    String exportSql();

    /**
     * 执行导入脚本：先创建当前库快照，失败自动回滚，返回执行的语句条数。
     * 危险语句（删库 / 改权限 / TRUNCATE / 无 IF EXISTS 的 DROP TABLE 等）会被拒绝。
     */
    int restore(String sql);

    /** 创建快照并返回文件名（仅允许 [A-Za-z0-9_.-]） */
    String createSnapshot(String reason);

    /** 快照列表，按创建时间倒序 */
    List<SWBlogSnapshot> listSnapshots();

    /** 从快照恢复，不再自动创建快照，避免递归 */
    int restoreSnapshot(String fileName);

    /** 删除快照 */
    boolean deleteSnapshot(String fileName);

    /** 纯静态 SQL 安全校验，供单元测试直接调用 */
    static void validateSqlSafety(String sql) {
        SWBlogBackupSqlGuard.validate(sql);
    }

    /** 按分号切分 SQL，忽略引号内的分号 */
    static List<String> splitSql(String sql) {
        return SWBlogBackupSqlGuard.split(sql);
    }
}
