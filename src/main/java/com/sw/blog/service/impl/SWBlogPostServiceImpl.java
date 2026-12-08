package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogPostCategoryMapper;
import com.sw.blog.dao.SWBlogPostMapper;
import com.sw.blog.dao.SWBlogUserMapper;
import com.sw.blog.entity.*;
import com.sw.blog.service.SWBlogNotificationService;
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
        return swBlogPostMapper.insertSelective(swBlogPost);
    }

    @Override
    public SWBlogPost getSWBlogPostById(Long swBlogPostId) {
        return swBlogPostMapper.selectByPrimaryKey(swBlogPostId);
    }

    @Override
    public SWBlogPost getSWBlogPostForDetail(Long swBlogPostId) {
        SWBlogPost swBlogPost = swBlogPostMapper.selectByPrimaryKey(swBlogPostId);
        if (swBlogPost != null) {
            swBlogPost.setPostViews(swBlogPost.getPostViews() + 1);
            swBlogPostMapper.updateByPrimaryKeySelective(swBlogPost);
        }
        return swBlogPost;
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
}
