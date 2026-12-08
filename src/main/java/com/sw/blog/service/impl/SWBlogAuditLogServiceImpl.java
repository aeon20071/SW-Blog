/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.common.Constants;
import com.sw.blog.dao.SWBlogAuditLogMapper;
import com.sw.blog.entity.SWBlogAuditLog;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogAuditLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@Service
public class SWBlogAuditLogServiceImpl implements SWBlogAuditLogService {

    private static final Logger logger = LoggerFactory.getLogger(SWBlogAuditLogServiceImpl.class);

    @Autowired
    private SWBlogAuditLogMapper auditLogMapper;

    @Override
    public void record(HttpSession session, String ip, String action,
                       String targetType, Long targetId, String detail) {
        SWBlogAuditLog log = new SWBlogAuditLog();
        SWBlogUser operator = session == null
                ? null : (SWBlogUser) session.getAttribute(Constants.USER_SESSION_KEY);
        log.setOperatorId(operator == null ? 0L : operator.getUserId());
        log.setOperatorName(operator == null ? "系统" : operator.getNickName());
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetail(detail == null ? "" : detail);
        log.setIp(ip == null ? "" : ip);
        try {
            auditLogMapper.insert(log);
        } catch (Exception e) {
            // 未执行 v5 迁移脚本时审计表不存在，不应阻断业务主流程
            logger.warn("审计日志写入失败（请先执行 SW-SQL-upgrade-v5.sql）：{}", e.getMessage());
        }
    }

    @Override
    public List<SWBlogAuditLog> getRecent(int limit) {
        try {
            return auditLogMapper.selectRecent(limit);
        } catch (Exception e) {
            logger.warn("审计日志读取失败（请先执行 SW-SQL-upgrade-v5.sql）：{}", e.getMessage());
            return new ArrayList<>();
        }
    }
}
