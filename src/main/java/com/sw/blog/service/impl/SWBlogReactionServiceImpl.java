package com.sw.blog.service.impl;

import com.sw.blog.dao.SWBlogPostMapper;
import com.sw.blog.dao.SWBlogReactionMapper;
import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogReaction;
import com.sw.blog.service.SWBlogPointsService;
import com.sw.blog.service.SWBlogReactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class SWBlogReactionServiceImpl implements SWBlogReactionService {

    @Autowired
    private SWBlogReactionMapper reactionMapper;

    @Autowired
    private SWBlogPostMapper postMapper;

    @Autowired
    private SWBlogPointsService pointsService;

    @Override
    public String resolveType(String targetType) {
        if ("post".equalsIgnoreCase(targetType)) {
            return POST_LIKE;
        }
        if ("comment".equalsIgnoreCase(targetType)) {
            return COMMENT_LIKE;
        }
        return null;
    }

    @Override
    @Transactional
    public Map<String, Object> toggleLike(String targetType, Long targetId, Long userId) {
        String type = resolveType(targetType);
        if (type == null || targetId == null || userId == null) {
            throw new IllegalArgumentException("互动目标参数错误");
        }
        boolean liked;
        if (reactionMapper.countExists(type, targetId, userId) > 0) {
            reactionMapper.deleteLike(type, targetId, userId);
            liked = false;
        } else {
            SWBlogReaction record = new SWBlogReaction();
            record.setTargetType(type);
            record.setTargetId(targetId);
            record.setUserId(userId);
            reactionMapper.insert(record);
            liked = true;
            // v3.4.0 文章被点赞给作者 +2 积分（取消点赞不扣，避免刷分/反复横跳）
            if (POST_LIKE.equals(type)) {
                SWBlogPost post = postMapper.selectByPrimaryKey(targetId);
                if (post != null && post.getPublishUserId() != null
                        && !post.getPublishUserId().equals(userId)) {
                    pointsService.addPoints(post.getPublishUserId(), SWBlogPointsService.POINTS_LIKED);
                }
            }
        }
        Map<String, Object> data = new HashMap<>();
        data.put("liked", liked);
        data.put("count", reactionMapper.countByTarget(type, targetId));
        return data;
    }

    @Override
    public long addShare(Long postId, Long userId) {
        SWBlogReaction record = new SWBlogReaction();
        record.setTargetType(POST_SHARE);
        record.setTargetId(postId);
        record.setUserId(userId);
        reactionMapper.insert(record);
        return reactionMapper.countByTarget(POST_SHARE, postId);
    }

    @Override
    public long count(String dbTargetType, Long targetId) {
        return reactionMapper.countByTarget(dbTargetType, targetId);
    }

    @Override
    public Map<Long, Long> countByTargets(String dbTargetType, List<Long> targetIds) {
        if (targetIds == null || targetIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, Long> result = new HashMap<>();
        for (Map<String, Object> row : reactionMapper.countByTargetIds(dbTargetType, targetIds)) {
            Object id = row.get("target_id");
            Object cnt = row.get("cnt");
            if (id instanceof Number && cnt instanceof Number) {
                result.put(((Number) id).longValue(), ((Number) cnt).longValue());
            }
        }
        return result;
    }

    @Override
    public Set<Long> likedIds(String dbTargetType, List<Long> targetIds, Long userId) {
        if (targetIds == null || targetIds.isEmpty() || userId == null) {
            return Collections.emptySet();
        }
        return new HashSet<>(reactionMapper.likedTargetIds(dbTargetType, targetIds, userId));
    }

    @Override
    public boolean hasLiked(String dbTargetType, Long targetId, Long userId) {
        return userId != null && reactionMapper.countExists(dbTargetType, targetId, userId) > 0;
    }

    @Override
    public long countAll(String dbTargetType) {
        return reactionMapper.countAll(dbTargetType);
    }
}
