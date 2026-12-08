package com.sw.blog.service;

import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogTitle;
import com.sw.blog.util.PageQueryUtil;
import com.sw.blog.util.PageResult;

import java.util.List;

public interface SWBlogPostService {

    /**
     * 保存帖子
     *
     * @param swBlogPost
     * @return
     */
    int savePost(SWBlogPost swBlogPost);

    /**
     * 获取详情
     *
     * @param swBlogPostId
     * @return
     */
    SWBlogPost getSWBlogPostById(Long swBlogPostId);

    /**
     * 获取详情&浏览数加1
     *
     * @param swBlogPostId
     * @return
     */
    SWBlogPost getSWBlogPostForDetail(Long swBlogPostId);

    /**
     * 修改帖子
     *
     * @param swBlogPost
     * @return
     */
    int updateSWBlogPost(SWBlogPost swBlogPost);

    /**
     * 删除帖子
     *
     * @param userId
     * @param postId
     * @return
     */
    int delSWBlogPost(Long userId, Long postId);

    /**
     * 首页帖子列表
     *
     * @param pageUtil
     * @return
     */
    PageResult getSWBlogPostPageForIndex(PageQueryUtil pageUtil);

    /**
     * 近期热议帖子列表
     *
     * @return
     */
    List getHotTopicSWBlogPostList();

    /**
     * 根据userId查询发布的所有帖子
     *
     * @return
     */
    List<SWBlogPost> getSWBlogPostList(Long userId);

    /**
     * 根据userId获取最近发帖列表
     *
     * @param userId
     * @return
     */
    List<SWBlogPost> getRecentPostListByUserId(Long userId);

    /**
     * 获取全部帖子
     * @return
     */
    List<SWBlogPost> getAllPost();


    /**
     * 改变帖子状态
     * @return
     */
    int changePostState(int state,Long post_id);


    int addtitle(SWBlogTitle title);

    int deltitle(Integer tid);

    List<SWBlogTitle> getAllTitle();

    /** v3.2.0 按 slug 取已发布文章 */
    SWBlogPost getPostBySlug(String slug);

    /** v3.2.0 相关文章（同分类） */
    List<SWBlogPost> getRelatedPosts(Long postId, Integer categoryId, Integer limit);

    /** v3.7.0 P1：正文末尾相关阅读（按共同标签） */
    List<SWBlogPost> getRelatedPostsByTags(Long postId, Integer limit);

    /** v3.2.0 原子自增阅读量 */
    int increaseViews(Long postId);

    /** v3.2.0 最新已发布文章（RSS / sitemap） */
    List<SWBlogPost> getLatestPublished(Integer limit);

    List<SWBlogPost> getAllPublishedForSitemap();

    /** v3.2.0 定时发布：把到点的 status=4 文章置为已发布 */
    int publishScheduledPosts();
}
