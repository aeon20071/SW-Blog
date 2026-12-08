package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogPostComment;
import com.sw.blog.util.PageQueryUtil;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface SWBlogPostCommentMapper {
    int deleteByPrimaryKey(Long commentId);

    int insert(SWBlogPostComment record);

    int insertSelective(SWBlogPostComment record);

    SWBlogPostComment selectByPrimaryKey(Long commentId);

    int updateByPrimaryKeySelective(SWBlogPostComment record);

    int updateByPrimaryKey(SWBlogPostComment record);

    int getTotalComments(PageQueryUtil pageUtil);

    List<SWBlogPostComment> findCommentList(PageQueryUtil pageUtil);

    List<SWBlogPostComment> getRecentCommentListByUserId(@Param("userId") Long userId);

    int getNumComment();

    /** v3.2.0 后台评论治理：按状态分页查询（status=null 表示全部） */
    List<SWBlogPostComment> findCommentsForAdmin(@Param("status") Byte status, @Param("start") Integer start,
                                                  @Param("limit") Integer limit);

    int countCommentsForAdmin(@Param("status") Byte status);

    /** v3.2.0 评论审核 / 标记垃圾 */
    int updateCommentStatus(@Param("commentId") Long commentId, @Param("status") Byte status);

    /** v3.2.0 多层回复：查某评论下的子评论 */
    List<SWBlogPostComment> findChildren(@Param("parentCommentId") Long parentCommentId);

    /** v3.2.0 待审评论数 */
    int countPending();
}