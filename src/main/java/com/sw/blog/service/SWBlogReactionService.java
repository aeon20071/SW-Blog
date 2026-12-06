package com.sw.blog.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 帖子 / 评论互动（v2.0.0）
 */
public interface SWBlogReactionService {

    String POST_LIKE = "post_like";
    String COMMENT_LIKE = "comment_like";
    String POST_SHARE = "post_share";

    /** 点赞 / 取消点赞，返回 {liked:boolean, count:long} */
    Map<String, Object> toggleLike(String targetType, Long targetId, Long userId);

    /** 记录一次分享并返回累计分享数 */
    long addShare(Long postId, Long userId);

    long count(String dbTargetType, Long targetId);

    /** 批量计数，避免列表页 N+1 查询 */
    Map<Long, Long> countByTargets(String dbTargetType, List<Long> targetIds);

    /** 当前用户在一批目标里点过赞的 id */
    Set<Long> likedIds(String dbTargetType, List<Long> targetIds, Long userId);

    boolean hasLiked(String dbTargetType, Long targetId, Long userId);

    long countAll(String dbTargetType);

    /** 把页面的 post / comment 转成数据库里的 target_type，非法值返回 null */
    String resolveType(String targetType);
}
