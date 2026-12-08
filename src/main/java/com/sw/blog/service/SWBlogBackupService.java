/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service;

import java.util.List;

/** 数据备份与恢复（v3.4.0 P2）。 */
public interface SWBlogBackupService {

    /** 列出可备份的业务表。 */
    List<String> listTables();

    /** 生成可直接用 mysql 客户端执行的 SQL 脚本（含建表语句与 INSERT 数据）。 */
    String exportSql();

    /** 执行导入脚本，返回执行的语句条数。仅允许单条语句以 ; 结尾，禁止多语句注入。 */
    int restore(String sql);
}
