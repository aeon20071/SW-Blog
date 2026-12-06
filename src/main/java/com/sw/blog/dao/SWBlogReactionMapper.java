package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogReaction;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface SWBlogReactionMapper {

    int insert(SWBlogReaction record);

    int countExists(@Param("targetType") String targetType,
                    @Param("targetId") Long targetId,
                    @Param("userId") Long userId);

    int deleteLike(@Param("targetType") String targetType,
                   @Param("targetId") Long targetId,
                   @Param("userId") Long userId);

    long countByTarget(@Param("targetType") String targetType,
                       @Param("targetId") Long targetId);

    /** key: target_id / cnt */
    List<Map<String, Object>> countByTargetIds(@Param("targetType") String targetType,
                                               @Param("targetIds") List<Long> targetIds);

    List<Long> likedTargetIds(@Param("targetType") String targetType,
                              @Param("targetIds") List<Long> targetIds,
                              @Param("userId") Long userId);

    long countAll(@Param("targetType") String targetType);
}
