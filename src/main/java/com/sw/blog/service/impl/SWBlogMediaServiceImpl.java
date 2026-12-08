/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.service.impl;

import com.sw.blog.common.Constants;
import com.sw.blog.dao.SWBlogMediaMapper;
import com.sw.blog.entity.SWBlogMedia;
import com.sw.blog.service.SWBlogMediaService;
import com.sw.blog.util.PageQueryUtil;
import com.sw.blog.util.PageResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SWBlogMediaServiceImpl implements SWBlogMediaService {

    private static final Logger logger = LoggerFactory.getLogger(SWBlogMediaServiceImpl.class);

    @Autowired
    private SWBlogMediaMapper mapper;

    @Override
    public void register(String fileName, String originalName, String url, String mimeType, long size, Long uploaderId) {
        if (fileName == null || fileName.isEmpty() || mapper.selectByFileName(fileName) != null) {
            return;
        }
        try {
            SWBlogMedia m = new SWBlogMedia();
            m.setFileName(fileName);
            m.setOriginalName(originalName == null ? "" : originalName);
            m.setFileUrl(url == null ? "" : url);
            m.setMimeType(mimeType == null ? "" : mimeType);
            m.setFileSize(size);
            m.setUploaderId(uploaderId == null ? 0L : uploaderId);
            mapper.insert(m);
        } catch (Exception e) {
            // 登记失败不影响上传主流程
            logger.warn("媒体库登记失败, fileName={}: {}", fileName, e.getMessage());
        }
    }

    @Override
    public PageResult list(int page) {
        int pageSize = 24;
        Map params = new HashMap();
        params.put("page", page);
        params.put("limit", pageSize);
        PageQueryUtil util = new PageQueryUtil(params);
        int total = mapper.countAll();
        int start = (util.getPage() - 1) * util.getLimit();
        List<SWBlogMedia> list = mapper.findPage(start, util.getLimit());
        return new PageResult(list, total, pageSize, util.getPage());
    }

    @Override
    public SWBlogMedia getById(Long mediaId) {
        return mediaId == null ? null : mapper.selectById(mediaId);
    }

    @Override
    public boolean delete(Long mediaId) {
        SWBlogMedia m = getById(mediaId);
        if (m == null) {
            return false;
        }
        // 先删磁盘物理文件（失败也允许删登记，避免遗留孤儿记录）
        try {
            File file = new File(Constants.FILE_UPLOAD_DIC + m.getFileName());
            if (file.exists() && !file.delete()) {
                logger.warn("媒体物理文件删除失败: {}", file.getAbsolutePath());
            }
        } catch (Exception e) {
            logger.warn("媒体物理文件删除异常: {}", e.getMessage());
        }
        return mapper.deleteById(mediaId) > 0;
    }

    @Override
    public Map<String, Object> storage() {
        Map<String, Object> map = mapper.storage();
        if (map == null) {
            map = new HashMap<>();
        }
        // 模板只做展示，容量换算放在后端，避免 SpEL 里的 Math.round 重载歧义
        long bytes = map.get("totalSize") instanceof Number ? ((Number) map.get("totalSize")).longValue() : 0L;
        map.put("totalMb", Math.round(bytes / 1024.0 / 1024.0 * 100) / 100.0);
        return map;
    }
}
