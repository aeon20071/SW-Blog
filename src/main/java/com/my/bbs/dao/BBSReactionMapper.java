package com.my.bbs.dao;

import com.my.bbs.entity.BBSReaction;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface BBSReactionMapper {

    int insert(BBSReaction record);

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
