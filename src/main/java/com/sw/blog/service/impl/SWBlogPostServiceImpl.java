package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogPostCategoryMapper;
import com.sw.blog.dao.SWBlogPostMapper;
import com.sw.blog.dao.SWBlogUserMapper;
import com.sw.blog.entity.*;
import com.sw.blog.service.SWBlogNotificationService;
import com.sw.blog.service.SWBlogPointsService;
import com.sw.blog.service.SWBlogPostService;
import com.sw.blog.util.BeanUtil;
import com.sw.blog.util.PageQueryUtil;
import com.sw.blog.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SWBlogPostServiceImpl implements SWBlogPostService {

    @Autowired
    private SWBlogPostCategoryMapper swBlogPostCategoryMapper;
    @Autowired
    private SWBlogPostMapper swBlogPostMapper;
    @Autowired
    private SWBlogUserMapper swBlogUserMapper;

    @Autowired
    private SWBlogNotificationService notificationService;

    @Autowired
    private SWBlogPointsService pointsService;

    @Override
    public int savePost(SWBlogPost swBlogPost) {
        SWBlogUser swBlogUser = swBlogUserMapper.selectByPrimaryKey(swBlogPost.getPublishUserId());
        if (swBlogUser == null || swBlogUser.isMuted() || swBlogUser.isBanned()) {
            //账号已被封禁
            return 0;
        }

        SWBlogPostCategory swBlogPostCategory = swBlogPostCategoryMapper.selectByPrimaryKey(swBlogPost.getPostCategoryId());
        if (swBlogPostCategory == null) {
            //分类数据错误
            return 0;
        }
        int inserted = swBlogPostMapper.insertSelective(swBlogPost);
        // v3.4.0 通过审核的正式文章才计积分（草稿/定时不计，避免重复加分）
        if (inserted > 0 && swBlogPost.getPostStatus() != null && swBlogPost.getPostStatus() == 1) {
            pointsService.addPoints(swBlogPost.getPublishUserId(), SWBlogPointsService.POINTS_POST);
            pointsService.checkAndGrantBadges(swBlogPost.getPublishUserId());
        }
        return inserted;
    }

    @Override
    public SWBlogPost getSWBlogPostById(Long swBlogPostId) {
        return swBlogPostMapper.selectByPrimaryKey(swBlogPostId);
    }

    @Override
    public SWBlogPost getSWBlogPostForDetail(Long swBlogPostId) {
        // v3.2.0：阅读量自增改由 SWBlogPostViewService 防刷后按原子 SQL 处理，
        // 这里只负责取数，避免刷新一次涨一次。
        return swBlogPostMapper.selectByPrimaryKey(swBlogPostId);
    }

    @Override
    public int updateSWBlogPost(SWBlogPost swBlogPost) {
        SWBlogUser swBlogUser = swBlogUserMapper.selectByPrimaryKey(swBlogPost.getPublishUserId());

        if (swBlogUser == null || swBlogUser.isMuted() || swBlogUser.isBanned()) {
            //账号已被封禁
            return 0;
        }

        SWBlogPostCategory swBlogPostCategory = swBlogPostCategoryMapper.selectByPrimaryKey(swBlogPost.getPostCategoryId());
        if (swBlogPostCategory == null) {
            //分类数据错误
            return 0;
        }

        return swBlogPostMapper.updateByPrimaryKeySelective(swBlogPost);
    }

    @Override
    public int delSWBlogPost(Long userId, Long postId) {
        SWBlogUser swBlogUser = swBlogUserMapper.selectByPrimaryKey(userId);

        if (swBlogUser == null || swBlogUser.isMuted() || swBlogUser.isBanned()) {
            //账号已被封禁
            return 0;
        }

        SWBlogPost swBlogPost = swBlogPostMapper.selectByPrimaryKey(postId);
        // 对象不为空且发帖人为当前登录用户才可以删除
        if (swBlogPost != null && swBlogPost.getPublishUserId().equals(userId)) {
            return swBlogPostMapper.deleteByPrimaryKey(postId);
        }
        return 0;
    }

    @Override
    public PageResult getSWBlogPostPageForIndex(PageQueryUtil pageUtil) {
        //查询帖子数据
        int total = swBlogPostMapper.getTotalSWBlogPosts(pageUtil);
        List<SWBlogPost> swBlogPostList = swBlogPostMapper.findSWBlogPostList(pageUtil);
        List<SWBlogPostListEntity> swBlogPostListEntities = new ArrayList<>();
        //数据格式转换
        if (!CollectionUtils.isEmpty(swBlogPostList)) {
            swBlogPostListEntities = BeanUtil.copyList(swBlogPostList, SWBlogPostListEntity.class);
            List<Long> userIds = swBlogPostListEntities.stream().map(SWBlogPostListEntity::getPublishUserId).collect(Collectors.toList());
            //查询user数据
            List<SWBlogUser> swBlogUsers = swBlogUserMapper.selectByPrimaryKeys(userIds);
            if (!CollectionUtils.isEmpty(swBlogUsers)) {
                //封装user数据
                Map<Long, SWBlogUser> swBlogUserMap = swBlogUsers.stream().collect(Collectors.toMap(SWBlogUser::getUserId, Function.identity(), (entity1, entity2) -> entity1));
                for (SWBlogPostListEntity swBlogPostListEntity : swBlogPostListEntities) {
                    if (swBlogUserMap.containsKey(swBlogPostListEntity.getPublishUserId())) {
                        //设置头像字段和昵称字段
                        SWBlogUser tempUser = swBlogUserMap.get(swBlogPostListEntity.getPublishUserId());
                        swBlogPostListEntity.setHeadImgUrl(tempUser.getHeadImgUrl());
                        swBlogPostListEntity.setNickName(tempUser.getNickName());
                    }
                }
            }
        }
        PageResult pageResult = new PageResult(swBlogPostListEntities, total, pageUtil.getLimit(), pageUtil.getPage());
        return pageResult;
    }

    @Override
    public List getHotTopicSWBlogPostList() {
        List<SWBlogPost> swBlogPostList = swBlogPostMapper.getHotTopicSWBlogPostList();
        List<HotTopicSWBlogPostListEntity> hotTopicSWBlogPostList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(swBlogPostList)) {
            hotTopicSWBlogPostList = BeanUtil.copyList(swBlogPostList, HotTopicSWBlogPostListEntity.class);
        }
        return hotTopicSWBlogPostList;
    }

    @Override
    public List<SWBlogPost> getSWBlogPostList(Long userId) {
        return swBlogPostMapper.getSWBlogPostList(userId, "all");
    }

    @Override
    public List<SWBlogPost> getRecentPostListByUserId(Long userId) {
        return swBlogPostMapper.getSWBlogPostList(userId, "recent");
    }

    @Override
    public List<SWBlogPost> getAllPost() {
        return swBlogPostMapper.getAllPost();
    }

    @Override
    public int changePostState(int state, Long post_id) {
        SWBlogPost old = swBlogPostMapper.selectByIdAnyStatus(post_id);
        int rows = swBlogPostMapper.changePostState(state, post_id);
        // 待审(0) → 通过(1)：给作者发「审核通过」通知，系统触发 senderId=0
        if (old != null && rows > 0 && old.getPostStatus() != null
                && old.getPostStatus().intValue() == 0 && state == 1) {
            SWBlogNotification notification = new SWBlogNotification();
            notification.setReceiverId(old.getPublishUserId());
            notification.setSenderId(0L);
            notification.setType(SWBlogNotificationService.TYPE_POST_APPROVED);
            notification.setPostId(old.getPostId());
            String title = old.getPostTitle() == null ? "" : old.getPostTitle();
            notification.setContent("你的文章《" + (title.length() > 30 ? title.substring(0, 30) + "…" : title) + "》已审核通过");
            notificationService.notify(notification);
            // v3.4.0 待审文章通过时才计发帖积分
            pointsService.addPoints(old.getPublishUserId(), SWBlogPointsService.POINTS_POST);
        }
        return rows;
    }

    @Override
    public int addtitle(SWBlogTitle title) {
        return swBlogPostMapper.addtitle(title);
    }

    @Override
    public int deltitle(Integer tid) {
        return swBlogPostMapper.deltitle(tid);
    }

    @Override
    public List<SWBlogTitle> getAllTitle() {
        return swBlogPostMapper.getAllTitle();
    }

    @Override
    public SWBlogPost getPostBySlug(String slug) {
        return swBlogPostMapper.selectBySlug(slug);
    }

    @Override
    public List<SWBlogPost> getRelatedPosts(Long postId, Integer categoryId, Integer limit) {
        return swBlogPostMapper.findRelatedPosts(postId, categoryId, limit == null ? 5 : limit);
    }

    @Override
    public List<SWBlogPost> getRelatedPostsByTags(Long postId, Integer limit) {
        return swBlogPostMapper.findRelatedByTags(postId, limit == null ? 5 : limit);
    }

    @Override
    public int increaseViews(Long postId) {
        return swBlogPostMapper.increaseViews(postId);
    }

    @Override
    public List<SWBlogPost> getLatestPublished(Integer limit) {
        return swBlogPostMapper.findLatestPublished(limit);
    }

    @Override
    public List<SWBlogPost> getAllPublishedForSitemap() {
        return swBlogPostMapper.findAllPublishedForSitemap();
    }

    @Override
    public int publishScheduledPosts() {
        // 到点的定时帖子：status 4 -> 1。用现有 update 逐条处理，保持简单可靠。
        int count = 0;
        for (SWBlogPost p : swBlogPostMapper.getAllPost()) {
            if (p.getPostStatus() != null && p.getPostStatus() == 4
                    && p.getScheduledTime() != null
                    && !p.getScheduledTime().after(new java.util.Date())) {
                p.setPostStatus((byte) 1);
                if (swBlogPostMapper.updateByPrimaryKeySelective(p) > 0) {
                    count++;
                }
            }
        }
        return count;
    }
}
