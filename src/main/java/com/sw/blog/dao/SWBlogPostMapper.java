package com.sw.blog.dao;

import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogTitle;
import com.sw.blog.util.PageQueryUtil;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface SWBlogPostMapper {
    int deleteByPrimaryKey(Long postId);

    int insert(SWBlogPost record);

    int insertSelective(SWBlogPost record);

    SWBlogPost selectByPrimaryKey(Long postId);

    /** 不限审核状态取帖子（审核流转前判断旧状态用） */
    SWBlogPost selectByIdAnyStatus(Long postId);

    List<SWBlogPost> selectByPrimaryKeys(@Param("postIds")List<Long> postIds);

    int updateByPrimaryKeySelective(SWBlogPost record);

    int updateByPrimaryKeyWithBLOBs(SWBlogPost record);

    int updateByPrimaryKey(SWBlogPost record);

    int getTotalSWBlogPosts(PageQueryUtil pageUtil);

    List<SWBlogPost> findSWBlogPostList(PageQueryUtil pageUtil);

    List<SWBlogPost> getHotTopicSWBlogPostList();

    List<SWBlogPost> getSWBlogPostList(@Param("userId") Long userId,@Param("period") String period);

    List<SWBlogPost> getAllPost();

    int changePostState(@Param("state") int state,@Param("postId") Long post_id);

    int addtitle(SWBlogTitle title);

    int deltitle(@Param("tid") Integer tid);

    List<SWBlogTitle> getAllTitle();

    /** v3.2.0 全文搜索：标题 + 摘要 + 正文匹配 */
    List<SWBlogPost> findSWBlogPostListByFullText(PageQueryUtil pageUtil);

    int getTotalSWBlogPostsByFullText(PageQueryUtil pageUtil);

    /** v3.2.0 相关文章：同分类的其他已发布文章 */
    List<SWBlogPost> findRelatedPosts(@Param("postId") Long postId, @Param("categoryId") Integer categoryId,
                                       @Param("limit") Integer limit);

    /** v3.7.0 P1：正文末尾「相关阅读」——按共同标签数排序 */
    List<SWBlogPost> findRelatedByTags(@Param("postId") Long postId, @Param("limit") Integer limit);

    /** v3.2.0 按 slug 取已发布文章 */
    SWBlogPost selectBySlug(@Param("slug") String slug);

    /** v3.2.0 原子增加阅读量（防刷后调用） */
    int increaseViews(@Param("postId") Long postId);

    /** v3.2.0 生成 RSS 用：最近 N 篇已发布文章 */
    List<SWBlogPost> findLatestPublished(@Param("limit") Integer limit);

    /** v3.2.0 sitemap 用：全部已发布文章id与更新时间 */
    List<SWBlogPost> findAllPublishedForSitemap();

    /** v3.6.0 P0 搜索：多关键词 AND 匹配，按相关度排序 */
    List<SWBlogPost> searchPosts(PageQueryUtil pageUtil);

    int countSearchPosts(PageQueryUtil pageUtil);
}