package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogPostCollectMapper;
import com.sw.blog.dao.SWBlogPostMapper;
import com.sw.blog.dao.SWBlogUserMapper;
import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogPostCollect;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogPostCollectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SWBlogPostCollectServiceImpl implements SWBlogPostCollectService {

    @Autowired
    private SWBlogPostCollectMapper swBlogPostCollectMapper;

    @Autowired
    private SWBlogPostMapper swBlogPostMapper;

    @Autowired
    private SWBlogUserMapper swBlogUserMapper;

    @Override
    @Transactional
    public Boolean addCollectRecord(Long userId, Long postId) {

        SWBlogPostCollect swBlogPostCollect = swBlogPostCollectMapper.selectByUserIdAndPostId(userId, postId);

        SWBlogUser swBlogUser = swBlogUserMapper.selectByPrimaryKey(userId);

        if (swBlogUser == null || swBlogUser.isMuted() || swBlogUser.isBanned()) {
            //账号已被封禁
            return false;
        }

        if (swBlogPostCollect != null) {
            return true;
        } else {
            swBlogPostCollect = new SWBlogPostCollect();
            swBlogPostCollect.setPostId(postId);
            swBlogPostCollect.setUserId(userId);

            //收藏数量加1
            SWBlogPost swBlogPost = swBlogPostMapper.selectByPrimaryKey(postId);

            swBlogPost.setPostCollects(swBlogPost.getPostCollects() + 1);

            if (swBlogPostCollectMapper.insertSelective(swBlogPostCollect) > 0 && swBlogPostMapper.updateByPrimaryKey(swBlogPost) > 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    @Transactional
    public Boolean deleteCollectRecord(Long userId, Long postId) {

        SWBlogPostCollect swBlogPostCollect = swBlogPostCollectMapper.selectByUserIdAndPostId(userId, postId);

        SWBlogUser swBlogUser = swBlogUserMapper.selectByPrimaryKey(userId);

        if (swBlogUser == null || swBlogUser.isMuted() || swBlogUser.isBanned()) {
            //账号已被封禁
            return false;
        }

        if (swBlogPostCollect == null) {
            return true;
        } else {
            //收藏数量减1
            SWBlogPost swBlogPost = swBlogPostMapper.selectByPrimaryKey(postId);

            Long collectCount = swBlogPost.getPostCollects() - 1;
            if (collectCount >= 0) {
                swBlogPost.setPostCollects(collectCount);
            }

            if (swBlogPostCollectMapper.deleteByPrimaryKey(swBlogPostCollect.getRecordId()) > 0 && swBlogPostMapper.updateByPrimaryKey(swBlogPost) > 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Boolean validUserCollect(Long userId, Long postId) {
        SWBlogPostCollect swBlogPostCollect = swBlogPostCollectMapper.selectByUserIdAndPostId(userId, postId);
        if (swBlogPostCollect == null) {
            return false;
        }
        return true;
    }

    @Override
    public List<SWBlogPost> getCollectRecordsByUserId(Long userId) {

        List<SWBlogPostCollect> swBlogPostCollects = swBlogPostCollectMapper.listByUserId(userId);

        if (!CollectionUtils.isEmpty(swBlogPostCollects)) {
            List<Long> postIds = swBlogPostCollects.stream().map(SWBlogPostCollect::getPostId).collect(Collectors.toList());
            List<SWBlogPost> swBlogPosts = swBlogPostMapper.selectByPrimaryKeys(postIds);
            return swBlogPosts;
        }

        return null;
    }
}
