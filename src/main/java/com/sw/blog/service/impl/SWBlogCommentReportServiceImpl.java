/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogCommentReportMapper;
import com.sw.blog.dao.SWBlogPostCommentMapper;
import com.sw.blog.entity.SWBlogCommentReport;
import com.sw.blog.entity.SWBlogPostComment;
import com.sw.blog.service.SWBlogCommentReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SWBlogCommentReportServiceImpl implements SWBlogCommentReportService {

    @Autowired
    private SWBlogCommentReportMapper mapper;
    @Autowired
    private SWBlogPostCommentMapper commentMapper;

    @Override
    public boolean report(Long commentId, Long reporterId, String reason) {
        if (commentId == null || reporterId == null) {
            return false;
        }
        SWBlogPostComment comment = commentMapper.selectByPrimaryKey(commentId);
        if (comment == null) {
            return false;
        }
        if (mapper.selectByUserAndComment(commentId, reporterId) != null) {
            return false;
        }
        SWBlogCommentReport r = new SWBlogCommentReport();
        r.setCommentId(commentId);
        r.setReporterId(reporterId);
        r.setReason(reason == null ? "" : reason);
        r.setStatus((byte) 0);
        return mapper.insertSelective(r) > 0;
    }

    @Override
    public List<SWBlogCommentReport> findByStatus(Byte status, Integer limit) {
        return mapper.findByStatus(status, limit == null ? 100 : limit);
    }

    @Override
    public int countPending() {
        return mapper.countPending();
    }

    @Override
    @Transactional
    public boolean handle(Long reportId, Byte status) {
        SWBlogCommentReport r = mapper.selectById(reportId);
        if (r == null) {
            return false;
        }
        int rows = mapper.updateStatus(reportId, status);
        // 处理：把被举报评论标为垃圾并软删；忽略：保留评论
        if (rows > 0 && status != null && status == 1 && r.getCommentId() != null) {
            mapper.markCommentSpam(r.getCommentId());
        }
        return rows > 0;
    }
}
