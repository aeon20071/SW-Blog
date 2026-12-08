package com.sw.blog.service.impl;

import com.sw.blog.common.SWBlogModerationDecision;
import com.sw.blog.dao.SWBlogPostCommentMapper;
import com.sw.blog.dao.SWBlogPostMapper;
import com.sw.blog.dao.SWBlogUserMapper;
import com.sw.blog.entity.*;
import com.sw.blog.service.SWBlogModerationService;
import com.sw.blog.service.SWBlogNotificationService;
import com.sw.blog.service.SWBlogPointsService;
import com.sw.blog.service.SWBlogPostCommentService;
import com.sw.blog.service.SWBlogSiteConfigService;
import com.sw.blog.util.BeanUtil;
import com.sw.blog.util.MentionUtil;
import com.sw.blog.util.SensitiveWordUtil;
import com.sw.blog.util.PageQueryUtil;
import com.sw.blog.util.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SWBlogPostCommentServiceImpl implements SWBlogPostCommentService {

    @Autowired
    private SWBlogPostCommentMapper swBlogPostCommentMapper;

    @Autowired
    private SWBlogPostMapper swBlogPostMapper;

    @Autowired
    private SWBlogUserMapper swBlogUserMapper;

    @Autowired
    private SWBlogNotificationService notificationService;

    @Autowired
    private SWBlogSiteConfigService siteConfigService;

    @Autowired
    private SWBlogPointsService pointsService;

    @Autowired
    private SWBlogModerationService moderationService;

    @Override
    @Transactional
    public Boolean addPostComment(SWBlogPostComment postComment) {
        SWBlogPost swBlogPost = swBlogPostMapper.selectByPrimaryKey(postComment.getPostId());
        if (swBlogPost == null) {
            return false;
        }
        SWBlogUser swBlogUser = swBlogUserMapper.selectByPrimaryKey(postComment.getCommentUserId());

        if (swBlogUser == null || swBlogUser.isMuted() || swBlogUser.isBanned()) {
            //账号已被封禁
            return false;
        }
        // v3.2.0 敏感词过滤：命中则替换为 *；审核必须使用替换前的原文
        String[] words = siteConfigService.sensitiveWords();
        String originalBody = postComment.getCommentBody();
        String body = SensitiveWordUtil.replace(originalBody, words);
        postComment.setCommentBody(body);
        // v3.2.0 评论先审后发开关 + v3.5.0 自动审核结论
        boolean audit = siteConfigService.commentAuditEnabled();
        SWBlogModerationResult moderationResult = null;
        if (moderationService.isCommentAutoEnabled()) {
            moderationResult = moderationService.reviewComment(swBlogUser, originalBody);
            if (moderationResult.getDecision() == SWBlogModerationDecision.REJECT) {
                // 垃圾评论静默丢弃，记录决策供后台统计与追溯
                moderationService.record("comment", 0L, swBlogUser.getUserId(), moderationResult);
                return false;
            }
            audit = audit || moderationResult.getDecision() == SWBlogModerationDecision.PENDING;
        }
        postComment.setCommentStatus((byte) (audit ? 0 : 1));

        // v3.7.0 P1：解析 @提及并落库，通过审核后通知被提及者
        List<String> mentionNames = MentionUtil.parse(originalBody);
        List<Long> mentionUserIds = new ArrayList<>();
        for (String nick : mentionNames) {
            for (SWBlogUser candidate : swBlogUserMapper.getUserBySearch(nick)) {
                if (nick.equals(candidate.getNickName()) && !mentionUserIds.contains(candidate.getUserId())
                        && !candidate.getUserId().equals(postComment.getCommentUserId())) {
                    mentionUserIds.add(candidate.getUserId());
                }
            }
        }
        postComment.setMentionUserIds(MentionUtil.joinUserIds(mentionUserIds));
        postComment.setFolded((byte) 0);

        swBlogPost.setPostComments(swBlogPost.getPostComments() + 1);

        boolean ok = swBlogPostCommentMapper.insertSelective(postComment) > 0
                && swBlogPostMapper.updateByPrimaryKeySelective(swBlogPost) > 0;
        if (ok && moderationResult != null) {
            moderationService.record("comment", postComment.getCommentId(), swBlogUser.getUserId(), moderationResult);
        }
        if (ok && !audit) {
            // 待审评论不触发通知，审核通过后再通知
            sendCommentNotification(swBlogPost, swBlogUser, postComment);
            sendMentionNotifications(swBlogPost, swBlogUser, postComment, mentionUserIds);
            // v3.4.0 通过的评论 +5 积分
            pointsService.addPoints(postComment.getCommentUserId(), SWBlogPointsService.POINTS_COMMENT);
        }
        return ok;
    }

    /**
     * 一级评论通知帖主；楼中楼回复通知被回复者；自己操作不通知自己。
     */
    private void sendCommentNotification(SWBlogPost post, SWBlogUser commenter, SWBlogPostComment comment) {
        String summary = comment.getCommentBody() == null ? "" : comment.getCommentBody().trim();
        if (summary.length() > 30) {
            summary = summary.substring(0, 30) + "…";
        }
        Long parentUserId = comment.getParentCommentUserId();
        if (parentUserId != null && parentUserId > 0) {
            SWBlogUser parentUser = swBlogUserMapper.selectByPrimaryKey(parentUserId);
            if (parentUser != null && !parentUserId.equals(comment.getCommentUserId())) {
                SWBlogNotification notification = new SWBlogNotification();
                notification.setReceiverId(parentUserId);
                notification.setSenderId(comment.getCommentUserId());
                notification.setType(SWBlogNotificationService.TYPE_COMMENT_REPLY);
                notification.setPostId(post.getPostId());
                notification.setCommentId(comment.getCommentId());
                notification.setContent("回复了你的评论：" + summary);
                notificationService.notify(notification);
            }
            return;
        }
        Long postOwnerId = post.getPublishUserId();
        if (postOwnerId != null && !postOwnerId.equals(comment.getCommentUserId())) {
            SWBlogNotification notification = new SWBlogNotification();
            notification.setReceiverId(postOwnerId);
            notification.setSenderId(comment.getCommentUserId());
            notification.setType(SWBlogNotificationService.TYPE_POST_REPLY);
            notification.setPostId(post.getPostId());
            notification.setCommentId(comment.getCommentId());
            notification.setContent("评论了你的帖子：" + summary);
            notificationService.notify(notification);
        }
    }

    /** v3.7.0 P1：@提及通知（去重，不通知自己） */
    private void sendMentionNotifications(SWBlogPost post, SWBlogUser commenter,
                                          SWBlogPostComment comment, List<Long> mentionedUserIds) {
        if (mentionedUserIds == null || mentionedUserIds.isEmpty()) {
            return;
        }
        for (Long uid : mentionedUserIds) {
            if (uid == null || uid.equals(commenter.getUserId())) {
                continue;
            }
            SWBlogNotification n = new SWBlogNotification();
            n.setReceiverId(uid);
            n.setSenderId(commenter.getUserId());
            n.setType(SWBlogNotificationService.TYPE_COMMENT_REPLY);
            n.setPostId(post.getPostId());
            n.setCommentId(comment.getCommentId());
            n.setContent("在评论中提到了你：" + (comment.getCommentBody() == null ? "" : comment.getCommentBody()));
            notificationService.notify(n);
        }
    }

    @Override
    @Transactional
    public Boolean delPostComment(Long commentId, Long userId) {

        SWBlogPostComment swBlogPostComment = swBlogPostCommentMapper.selectByPrimaryKey(commentId);
        //评论不存在，不能删除
        if (swBlogPostComment == null) {
            return false;
        }

        SWBlogUser swBlogUser = swBlogUserMapper.selectByPrimaryKey(userId);

        if (swBlogUser == null || swBlogUser.isMuted() || swBlogUser.isBanned()) {
            //账号已被封禁
            return false;
        }

        SWBlogPost swBlogPost = swBlogPostMapper.selectByPrimaryKey(swBlogPostComment.getPostId());

        //评论所关联的帖子不存在，不能删除
        if (swBlogPost == null) {
            return false;
        }

        Long commentCount = swBlogPost.getPostComments() - 1;
        if (commentCount >= 0) {
            swBlogPost.setPostComments(commentCount);
        }

        if (userId.equals(swBlogPostComment.getCommentUserId()) || userId.equals(swBlogPost.getPublishUserId())) {
            //这条评论所关联的user或者这条评论所关联帖子的user都可以删除该评论
            //即评论者和发帖者都可以删帖
            return swBlogPostCommentMapper.deleteByPrimaryKey(commentId) > 0 && swBlogPostMapper.updateByPrimaryKeySelective(swBlogPost) > 0;
        }

        return false;
    }

    @Override
    public PageResult getCommentsByPostId(Long postId, int commentPage) {
        return getCommentsByPostId(postId, commentPage, "new");
    }

    @Override
    public PageResult getCommentsByPostId(Long postId, int commentPage, String sort) {
        Map params = new HashMap();
        params.put("postId", postId);
        params.put("page", commentPage);
        params.put("limit", 6);//每页展示6条评论
        params.put("sort", "hot".equals(sort) ? "hot" : "new");
        PageQueryUtil pageUtil = new PageQueryUtil(params);
        //查询评论数据
        int total = swBlogPostCommentMapper.getTotalComments(pageUtil);
        List<SWBlogPostComment> commentList = swBlogPostCommentMapper.findCommentList(pageUtil);
        List<SWBlogCommentListEntity> swBlogCommentListEntities = new ArrayList<>();
        //数据格式转换
        if (!CollectionUtils.isEmpty(commentList)) {
            swBlogCommentListEntities = BeanUtil.copyList(commentList, SWBlogCommentListEntity.class);
            //当前评论者的userId
            List<Long> userIds = swBlogCommentListEntities.stream().map(SWBlogCommentListEntity::getCommentUserId).collect(Collectors.toList());
            //被回复评论的评论者userId
            List<Long> parentUserIds = swBlogCommentListEntities.stream().map(SWBlogCommentListEntity::getParentCommentUserId).collect(Collectors.toList());
            //分别查询user数据
            List<SWBlogUser> swBlogUsers = swBlogUserMapper.selectByPrimaryKeys(userIds);
            List<SWBlogUser> parentUsers = swBlogUserMapper.selectByPrimaryKeys(parentUserIds);
            if (!CollectionUtils.isEmpty(swBlogUsers)) {
                //封装user数据
                Map<Long, SWBlogUser> swBlogUserMap = swBlogUsers.stream().collect(Collectors.toMap(SWBlogUser::getUserId, Function.identity(), (entity1, entity2) -> entity1));
                for (SWBlogCommentListEntity swBlogCommentListEntity : swBlogCommentListEntities) {
                    if (swBlogUserMap.containsKey(swBlogCommentListEntity.getCommentUserId())) {
                        //设置头像字段和昵称字段
                        SWBlogUser tempUser = swBlogUserMap.get(swBlogCommentListEntity.getCommentUserId());
                        swBlogCommentListEntity.setHeadImgUrl(tempUser.getHeadImgUrl());
                        swBlogCommentListEntity.setNickName(tempUser.getNickName());
                    }
                }
            }
            if (!CollectionUtils.isEmpty(parentUsers)) {
                // v2.0.0：回复关系改为独立的「回复 @昵称」徽标展示，不再把前缀硬塞进正文，
                // 避免正文被污染、编辑/删除后残留 @ 文本。
                Map<Long, SWBlogUser> parentUserMap = parentUsers.stream().collect(Collectors.toMap(SWBlogUser::getUserId, Function.identity(), (entity1, entity2) -> entity1));
                for (SWBlogCommentListEntity swBlogCommentListEntity : swBlogCommentListEntities) {
                    if (parentUserMap.containsKey(swBlogCommentListEntity.getParentCommentUserId())) {
                        SWBlogUser tempUser = parentUserMap.get(swBlogCommentListEntity.getParentCommentUserId());
                        swBlogCommentListEntity.setReplyToNickName(tempUser.getNickName());
                    }
                }
            }

            // v3.7.0 P1：把 @提及用户 id 还原成昵称展示（折叠在控制器按点赞数判定）
            for (int i = 0; i < swBlogCommentListEntities.size(); i++) {
                SWBlogCommentListEntity dto = swBlogCommentListEntities.get(i);
                SWBlogPostComment raw = commentList.get(i);
                List<Long> mentioned = MentionUtil.parseUserIds(raw.getMentionUserIds());
                if (!mentioned.isEmpty()) {
                    // 补全提及用户昵称（可能不在本页评论者里）
                    List<SWBlogUser> mentionedUsers = swBlogUserMapper.selectByPrimaryKeys(mentioned);
                    StringBuilder sb = new StringBuilder();
                    if (mentionedUsers != null) {
                        for (SWBlogUser u : mentionedUsers) {
                            if (sb.length() > 0) {
                                sb.append(' ');
                            }
                            sb.append('@').append(u.getNickName());
                        }
                    }
                    dto.setMentionNames(sb.toString());
                }
            }
        }
        PageResult pageResult = new PageResult(swBlogCommentListEntities, total, pageUtil.getLimit(), pageUtil.getPage());
        return pageResult;
    }

    @Override
    public List<RecentCommentListEntity> getRecentCommentListByUserId(Long userId) {
        List<SWBlogPostComment> recentCommentList = swBlogPostCommentMapper.getRecentCommentListByUserId(userId);
        List<RecentCommentListEntity> recentCommentListEntities = new ArrayList<>();
        if (!CollectionUtils.isEmpty(recentCommentList)) {
            recentCommentListEntities = BeanUtil.copyList(recentCommentList, RecentCommentListEntity.class);
            //帖子id
            List<Long> postIds = recentCommentList.stream().map(SWBlogPostComment::getPostId).collect(Collectors.toList());
            //查询帖子数据
            List<SWBlogPost> swBlogPosts = swBlogPostMapper.selectByPrimaryKeys(postIds);
            if (!CollectionUtils.isEmpty(swBlogPosts)) {
                //封装帖子数据
                Map<Long, SWBlogPost> swBlogPostMap = swBlogPosts.stream().collect(Collectors.toMap(SWBlogPost::getPostId, Function.identity(), (entity1, entity2) -> entity1));
                for (RecentCommentListEntity recentCommentListEntity : recentCommentListEntities) {
                    if (swBlogPostMap.containsKey(recentCommentListEntity.getPostId())) {
                        //设置帖子标题
                        SWBlogPost swBlogPost = swBlogPostMap.get(recentCommentListEntity.getPostId());
                        recentCommentListEntity.setPostTitle(swBlogPost.getPostTitle());
                    }
                }
            }
        }
        return recentCommentListEntities;
    }

    @Override
    public int getNumComment() {
        return swBlogPostCommentMapper.getNumComment();
    }

    @Override
    public Boolean editComment(Long commentId, Long userId, String newBody) {
        if (commentId == null || userId == null || newBody == null || newBody.trim().isEmpty()) {
            return false;
        }
        if (newBody.trim().length() > 200) {
            return false;
        }
        SWBlogPostComment comment = swBlogPostCommentMapper.selectByPrimaryKey(commentId);
        if (comment == null || !userId.equals(comment.getCommentUserId())) {
            return false; // 仅作者本人可编辑
        }
        SWBlogUser user = swBlogUserMapper.selectByPrimaryKey(userId);
        if (user == null || user.isMuted() || user.isBanned()) {
            return false;
        }
        String[] words = siteConfigService.sensitiveWords();
        comment.setCommentBody(SensitiveWordUtil.replace(newBody, words));
        comment.setEditTime(new java.util.Date());
        return swBlogPostCommentMapper.updateByPrimaryKeySelective(comment) > 0;
    }

    @Override
    public List<SWBlogPostComment> findCommentsForAdmin(Byte status, Integer start, Integer limit) {
        return swBlogPostCommentMapper.findCommentsForAdmin(status, start, limit);
    }

    @Override
    public int countCommentsForAdmin(Byte status) {
        return swBlogPostCommentMapper.countCommentsForAdmin(status);
    }

    @Override
    public boolean updateCommentStatus(Long commentId, Byte status) {
        SWBlogPostComment old = swBlogPostCommentMapper.selectByPrimaryKey(commentId);
        boolean ok = swBlogPostCommentMapper.updateCommentStatus(commentId, status) > 0;
        // v3.4.0 待审(0) → 通过(1) 补发评论积分
        if (ok && old != null && status != null && status == 1
                && old.getCommentStatus() != null && old.getCommentStatus() == 0
                && old.getCommentUserId() != null) {
            pointsService.addPoints(old.getCommentUserId(), SWBlogPointsService.POINTS_COMMENT);
        }
        return ok;
    }

    @Override
    public int countPending() {
        return swBlogPostCommentMapper.countPending();
    }
}
