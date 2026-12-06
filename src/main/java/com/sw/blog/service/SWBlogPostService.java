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
}
