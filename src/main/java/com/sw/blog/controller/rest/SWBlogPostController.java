/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.controller.rest;

import com.sw.blog.common.Constants;
import com.sw.blog.common.ServiceResultEnum;
import com.sw.blog.common.SWBlogModerationDecision;
import com.sw.blog.common.SWBlogPermission;
import com.sw.blog.common.SWBlogRole;
import com.sw.blog.entity.*;
import com.sw.blog.service.*;
import com.sw.blog.util.HtmlSanitizer;
import com.sw.blog.util.MarkdownRenderer;
import com.sw.blog.util.PageResult;
import com.sw.blog.util.Result;
import com.sw.blog.util.ResultGenerator;
import com.sw.blog.util.SensitiveWordUtil;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
public class SWBlogPostController {
    @Resource
    private SWBlogPostService swBlogPostService;
    @Resource
    private SWBlogPostCategoryService swBlogPostCategoryService;
    @Resource
    private SWBlogUserService swBlogUserService;
    @Resource
    private SWBlogPostCollectService swBlogPostCollectService;
    @Resource
    private SWBlogPostCommentService swBlogPostCommentService;
    @Resource
    private SWBlogReactionService swBlogReactionService;
    @Resource
    private SWBlogTagService swBlogTagService;
    @Resource
    private SWBlogPostRevisionService revisionService;
    @Resource
    private SWBlogPostViewService viewService;
    @Resource
    private SWBlogSiteConfigService siteConfigService;
    @Resource
    private SWBlogModerationService moderationService;
    @Resource
    private SWBlogSubscriptionService subscriptionService;

    @GetMapping("detail/{postId}")
    public String postDetail(HttpServletRequest request, HttpServletResponse response,
                             @PathVariable(value = "postId") Long postId,
                             @RequestParam(value = "commentPage", required = false, defaultValue = "1") Integer commentPage,
                             @RequestParam(value = "commentSort", required = false, defaultValue = "new") String commentSort) {
        swBlogPostService.publishScheduledPosts();
        List<SWBlogPostCategory> swBlogPostCategories = swBlogPostCategoryService.getSWBlogPostCategories();
        if (CollectionUtils.isEmpty(swBlogPostCategories)) {
            return "error/error_404";
        }
        request.setAttribute("swBlogPostCategories", swBlogPostCategories);

        SWBlogPost swBlogPost = swBlogPostService.getSWBlogPostForDetail(postId);
        if (swBlogPost == null) {
            return "error/error_404";
        }
        // v3.1.0 纵深防御：历史正文也按当前白名单再清洗一次后才渲染
        swBlogPost.setPostContent(HtmlSanitizer.clean(swBlogPost.getPostContent()));
        request.setAttribute("swBlogPost", swBlogPost);

        // v3.2.0 阅读量防刷：同一访客当天只记一次有效浏览
        viewService.registerView(postId, request, response);
        swBlogPost.setPostViews(swBlogPostService.getSWBlogPostById(postId).getPostViews());

        // v3.2.0 SEO：canonical / OG / JSON-LD 数据
        String siteUrl = siteConfigService.get("site_url", "http://localhost:8080");
        request.setAttribute("canonicalUrl", siteUrl + "/detail/" + postId);
        request.setAttribute("postSummaryForMeta", StringUtils.hasLength(swBlogPost.getPostSummary())
                ? swBlogPost.getPostSummary() : siteConfigService.get("site_description", ""));
        request.setAttribute("postCoverForMeta", swBlogPost.getPostCover());
        // JSON-LD BlogPosting
        String authorName = swBlogUserSafeName(swBlogPost.getPublishUserId());
        String jsonLd = "{\"@context\":\"https://schema.org\",\"@type\":\"BlogPosting\","
                + "\"headline\":" + json(swBlogPost.getPostTitle())
                + ",\"description\":" + json(String.valueOf(request.getAttribute("postSummaryForMeta")))
                + ",\"datePublished\":" + json(new SimpleDateFormat("yyyy-MM-dd").format(swBlogPost.getCreateTime() == null ? new java.util.Date() : swBlogPost.getCreateTime()))
                + ",\"author\":{\"@type\":\"Person\",\"name\":" + json(authorName) + "},"
                + "\"mainEntityOfPage\":{\"@type\":\"WebPage\",\"@id\":" + json(siteUrl + "/detail/" + postId) + "}"
                + (StringUtils.hasLength(swBlogPost.getPostCover()) ? ",\"image\":" + json(swBlogPost.getPostCover()) : "")
                + "}";
        request.setAttribute("jsonLd", jsonLd);
        request.setAttribute("commentSort", "hot".equals(commentSort) ? "hot" : "new");

        // v3.2.0 标签与相关文章
        request.setAttribute("postTags", swBlogTagService.tagsOfPost(postId));
        request.setAttribute("relatedPosts", swBlogPostService.getRelatedPosts(postId, swBlogPost.getPostCategoryId(), 5));
        request.setAttribute("tagRelatedPosts", swBlogPostService.getRelatedPostsByTags(postId, 4));
        request.setAttribute("uniqueVisitors", viewService.countUniqueVisitors(postId));

        // 发帖用户信息
        SWBlogUser swBlogUser = swBlogUserService.getUserById(swBlogPost.getPublishUserId());
        if (swBlogUser == null) {
            return "error/error_404";
        }
        request.setAttribute("swBlogUser", swBlogUser);

        SWBlogUser currentUser = (SWBlogUser) request.getSession().getAttribute(Constants.USER_SESSION_KEY);
        Long currentUserId = currentUser == null ? null : currentUser.getUserId();
        request.setAttribute("currentUserId", currentUserId);
        request.setAttribute("currentUserCollectFlag",
                currentUserId != null && swBlogPostCollectService.validUserCollect(currentUserId, postId));

        request.setAttribute("currentUserLikeFlag", swBlogReactionService.hasLiked(SWBlogReactionService.POST_LIKE, postId, currentUserId));
        request.setAttribute("postLikeCount", swBlogReactionService.count(SWBlogReactionService.POST_LIKE, postId));
        request.setAttribute("postShareCount", swBlogReactionService.count(SWBlogReactionService.POST_SHARE, postId));

        request.setAttribute("hotTopicSWBlogPostList", swBlogPostService.getHotTopicSWBlogPostList());
        request.setAttribute("allTitle", swBlogPostService.getAllTitle());

        PageResult commentsPage = swBlogPostCommentService.getCommentsByPostId(postId, commentPage, commentSort);
        List<Long> commentIds = new ArrayList<>();
        for (Object item : commentsPage.getList()) {
            if (item instanceof SWBlogCommentListEntity) {
                commentIds.add(((SWBlogCommentListEntity) item).getCommentId());
            }
        }
        Map<Long, Long> commentLikeCounts = swBlogReactionService.countByTargets(SWBlogReactionService.COMMENT_LIKE, commentIds);
        Set<Long> likedCommentIds = swBlogReactionService.likedIds(SWBlogReactionService.COMMENT_LIKE, commentIds, currentUserId);
        for (Object item : commentsPage.getList()) {
            if (item instanceof SWBlogCommentListEntity) {
                SWBlogCommentListEntity comment = (SWBlogCommentListEntity) item;
                comment.setLikeCount(commentLikeCounts.getOrDefault(comment.getCommentId(), 0L));
                comment.setCurrentUserLiked(likedCommentIds.contains(comment.getCommentId()));
                // v3.7.0 P1：点赞数低于阈值的评论默认折叠（阈值 0 表示不折叠）
                int foldThreshold = parseInt(siteConfigService.get("comment_fold_threshold", "0"), 0);
                if (foldThreshold > 0 && comment.getLikeCount() < foldThreshold) {
                    comment.setFolded(true);
                }
            }
        }
        request.setAttribute("commentsPage", commentsPage);

        // v3.2.0 版本历史（编辑及以上可见）
        boolean canManage = currentUser != null && currentUser.hasPermission(SWBlogPermission.POST_EDIT_ANY);
        request.setAttribute("canManagePost", canManage);
        if (canManage) {
            request.setAttribute("revisions", revisionService.findByPostId(postId, 20));
        }
        return "jie/detail";
    }

    @GetMapping("editPostPage/{postId}")
    public String editPostPage(HttpServletRequest request, @PathVariable(value = "postId") Long postId) {
        SWBlogUser swBlogUser = (SWBlogUser) request.getSession().getAttribute(Constants.USER_SESSION_KEY);
        List<SWBlogPostCategory> swBlogPostCategories = swBlogPostCategoryService.getSWBlogPostCategories();
        if (CollectionUtils.isEmpty(swBlogPostCategories)) {
            return "error/error_404";
        }
        request.setAttribute("swBlogPostCategories", swBlogPostCategories);
        if (null == postId || postId < 0) {
            return "error/error_404";
        }
        SWBlogPost swBlogPost = swBlogPostService.getSWBlogPostById(postId);
        if (swBlogPost == null) {
            return "error/error_404";
        }
        if (!canEditPost(swBlogUser, swBlogPost)) {
            request.setAttribute("message", "非本人发帖且无编辑权限，无法修改");
            return "error/error";
        }
        request.setAttribute("swBlogPost", swBlogPost);
        request.setAttribute("postId", postId);
        request.setAttribute("postTags", swBlogTagService.tagsOfPost(postId));
        return "jie/edit";
    }

    @GetMapping("/addPostPage")
    public String addPostPage(HttpServletRequest request) {
        List<SWBlogPostCategory> swBlogPostCategories = swBlogPostCategoryService.getSWBlogPostCategories();
        if (CollectionUtils.isEmpty(swBlogPostCategories)) {
            return "error/error_404";
        }
        request.setAttribute("swBlogPostCategories", swBlogPostCategories);
        request.setAttribute("allTags", swBlogTagService.findAll());
        return "jie/add";
    }

    @PostMapping("/addPost")
    @ResponseBody
    public Result addPost(@RequestParam("postTitle") String postTitle,
                          @RequestParam("postCategoryId") Integer postCategoryId,
                          @RequestParam("postContent") String postContent,
                          @RequestParam("verifyCode") String verifyCode,
                          @RequestParam(value = "postSummary", required = false) String postSummary,
                          @RequestParam(value = "postCover", required = false) String postCover,
                          @RequestParam(value = "tags", required = false) String tags,
                          @RequestParam(value = "saveDraft", required = false, defaultValue = "false") boolean saveDraft,
                          @RequestParam(value = "scheduledTime", required = false) String scheduledTime,
                          @RequestParam(value = "postFormat", required = false, defaultValue = "0") Integer postFormat,
                          HttpSession httpSession) {
        if (!StringUtils.hasLength(postTitle)) {
            return ResultGenerator.genFailResult("postTitle参数错误");
        }
        if (null == postCategoryId || postCategoryId < 0) {
            return ResultGenerator.genFailResult("postCategoryId参数错误");
        }
        SWBlogPostCategory swBlogPostCategory = swBlogPostCategoryService.selectById(postCategoryId);
        if (null == swBlogPostCategory) {
            return ResultGenerator.genFailResult("postCategoryId参数错误");
        }
        if (!StringUtils.hasLength(postContent)) {
            return ResultGenerator.genFailResult("postContent参数错误");
        }
        if (postTitle.trim().length() > 32) {
            return ResultGenerator.genFailResult("标题过长");
        }
        if (postContent.trim().length() > 100000) {
            return ResultGenerator.genFailResult("内容过长");
        }
        Object savedCode = httpSession.getAttribute(Constants.VERIFY_CODE_KEY);
        if (!(savedCode instanceof String) || !verifyCode.trim().equalsIgnoreCase((String) savedCode)) {
            return ResultGenerator.genFailResult(ServiceResultEnum.LOGIN_VERIFY_CODE_ERROR.getResult());
        }
        // v3.7.0 P1：Markdown 写作——先渲染为 HTML，再统一走白名单清洗，杜绝 XSS
        boolean markdown = postFormat != null && postFormat == 1;
        String rendered = markdown ? MarkdownRenderer.render(postContent) : postContent;
        String safeContent = HtmlSanitizer.clean(rendered);
        if (!StringUtils.hasLength(safeContent) && !saveDraft) {
            return ResultGenerator.genFailResult("正文内容不合法");
        }
        SWBlogUser swBlogUser = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        SWBlogPost swBlogPost = new SWBlogPost();
        swBlogPost.setPublishUserId(swBlogUser.getUserId());
        swBlogPost.setPostTitle(postTitle);
        swBlogPost.setPostContent(safeContent);
        swBlogPost.setPostFormat((byte) (markdown ? 1 : 0));
        swBlogPost.setPostSource(markdown ? postContent : "");
        swBlogPost.setPostCategoryId(postCategoryId);
        swBlogPost.setPostCategoryName(swBlogPostCategory.getCategoryName());
        swBlogPost.setPostSummary(postSummary == null ? "" : postSummary.trim());
        swBlogPost.setPostCover(postCover == null ? "" : postCover.trim());
        swBlogPost.setPostSlug(buildSlug(postTitle));
        swBlogPost.setPostVersion(1);

        // v3.5.0 状态判定：草稿优先；其次定时发布；自动审核开启时按风险结论，否则按角色免审/待审
        SWBlogModerationResult moderationResult = null;
        if (saveDraft) {
            swBlogPost.setPostStatus((byte) 3);
        } else {
            SWBlogRole fresh = roleOf(swBlogUser.getUserId());
            boolean direct = fresh != null && fresh.atLeast(SWBlogRole.AUTHOR);
            Date scheduled = parseScheduled(scheduledTime);
            if (scheduled != null) {
                swBlogPost.setScheduledTime(scheduled);
                swBlogPost.setPostStatus((byte) 4); // 定时发布，到点后由访问触发发布
            } else if (moderationService.isPostAutoEnabled()) {
                moderationResult = moderationService.reviewPost(swBlogUser, postTitle, safeContent);
                if (moderationResult.getDecision() == SWBlogModerationDecision.REJECT) {
                    moderationService.record("post", 0L, swBlogUser.getUserId(), moderationResult);
                    return ResultGenerator.genFailResult("内容未通过自动审核：" + moderationResult.reasonText());
                }
                swBlogPost.setPostStatus((byte) (moderationResult.getDecision() == SWBlogModerationDecision.PASS ? 1 : 0));
            } else {
                swBlogPost.setPostStatus((byte) (direct ? 1 : 0));
            }
        }

        if (swBlogPostService.savePost(swBlogPost) > 0) {
            if (moderationResult != null) {
                moderationService.record("post", swBlogPost.getPostId(), swBlogUser.getUserId(), moderationResult);
            }
            swBlogTagService.syncPostTags(swBlogPost.getPostId(), tags);
            // v3.7.0 P1：直接发布的文章通知订阅者
            if (swBlogPost.getPostStatus() == 1) {
                subscriptionService.notifyNewPost(swBlogPost.getPostId(), postTitle, postSummary);
            }
            httpSession.removeAttribute(Constants.VERIFY_CODE_KEY);
            return ResultGenerator.genSuccessResult();
        } else {
            return ResultGenerator.genFailResult("请求失败，请检查参数及账号是否有操作权限");
        }
    }

    @PostMapping("/delPost/{postId}")
    @ResponseBody
    public Result delPost(@PathVariable("postId") Long postId, HttpSession httpSession) {
        if (null == postId || postId < 0) {
            return ResultGenerator.genFailResult("postId参数错误");
        }
        SWBlogUser swBlogUser = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        if (swBlogPostService.delSWBlogPost(swBlogUser.getUserId(), postId) > 0) {
            return ResultGenerator.genSuccessResult();
        } else {
            return ResultGenerator.genFailResult("请求失败，请检查参数及账号是否有操作权限");
        }
    }

    @PostMapping("/editPost")
    @ResponseBody
    public Result editPost(@RequestParam("postId") Long postId,
                           @RequestParam("postTitle") String postTitle,
                           @RequestParam("postCategoryId") Integer postCategoryId,
                           @RequestParam("postContent") String postContent,
                           @RequestParam("verifyCode") String verifyCode,
                           @RequestParam(value = "postSummary", required = false) String postSummary,
                           @RequestParam(value = "postCover", required = false) String postCover,
                           @RequestParam(value = "tags", required = false) String tags,
                           @RequestParam(value = "postFormat", required = false, defaultValue = "0") Integer postFormat,
                           HttpSession httpSession) {
        SWBlogUser swBlogUser = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        if (null == postId || postId < 0) {
            return ResultGenerator.genFailResult("postId参数错误");
        }
        SWBlogPost temp = swBlogPostService.getSWBlogPostById(postId);
        if (temp == null) {
            return ResultGenerator.genFailResult("postId参数错误");
        }
        if (!canEditPost(swBlogUser, temp)) {
            return ResultGenerator.genFailResult("非本人发帖且无编辑权限，无法修改");
        }
        if (!StringUtils.hasLength(postTitle)) {
            return ResultGenerator.genFailResult("postTitle参数错误");
        }
        if (null == postCategoryId || postCategoryId < 0) {
            return ResultGenerator.genFailResult("postCategoryId参数错误");
        }
        SWBlogPostCategory swBlogPostCategory = swBlogPostCategoryService.selectById(postCategoryId);
        if (null == swBlogPostCategory) {
            return ResultGenerator.genFailResult("postCategoryId参数错误");
        }
        if (!StringUtils.hasLength(postContent)) {
            return ResultGenerator.genFailResult("postContent参数错误");
        }
        if (postTitle.trim().length() > 32) {
            return ResultGenerator.genFailResult("标题过长");
        }
        if (postContent.trim().length() > 100000) {
            return ResultGenerator.genFailResult("内容过长");
        }
        Object savedCode = httpSession.getAttribute(Constants.VERIFY_CODE_KEY);
        if (!(savedCode instanceof String) || !verifyCode.trim().equalsIgnoreCase((String) savedCode)) {
            return ResultGenerator.genFailResult(ServiceResultEnum.LOGIN_VERIFY_CODE_ERROR.getResult());
        }
        boolean markdown = postFormat != null && postFormat == 1;
        String rendered = markdown ? MarkdownRenderer.render(postContent) : postContent;
        String safeContent = HtmlSanitizer.clean(rendered);
        if (!StringUtils.hasLength(safeContent)) {
            return ResultGenerator.genFailResult("正文内容不合法");
        }
        // v3.2.0 编辑前存档旧版本
        revisionService.archive(temp, swBlogUser.getUserId());
        temp.setPostTitle(postTitle);
        temp.setPostContent(safeContent);
        temp.setPostFormat((byte) (markdown ? 1 : 0));
        temp.setPostSource(markdown ? postContent : "");
        temp.setPostCategoryId(postCategoryId);
        temp.setPostCategoryName(swBlogPostCategory.getCategoryName());
        temp.setPostSummary(postSummary == null ? "" : postSummary.trim());
        temp.setPostCover(postCover == null ? "" : postCover.trim());
        temp.setPostVersion((temp.getPostVersion() == null ? 1 : temp.getPostVersion()) + 1);
        temp.setLastUpdateTime(new Date());
        if (swBlogPostService.updateSWBlogPost(temp) > 0) {
            swBlogTagService.syncPostTags(postId, tags);
            httpSession.removeAttribute(Constants.VERIFY_CODE_KEY);
            return ResultGenerator.genSuccessResult();
        } else {
            return ResultGenerator.genFailResult("请求失败，请检查参数及账号是否有操作权限");
        }
    }

    /** v3.2.0 查看历史版本正文（编辑及以上），返回可阅读的纯文本 */
    @GetMapping("/revision/{revisionId}")
    @ResponseBody
    public String viewRevision(HttpServletRequest request, @PathVariable("revisionId") Long revisionId) {
        SWBlogUser user = (SWBlogUser) request.getSession().getAttribute(Constants.USER_SESSION_KEY);
        if (user == null || !user.hasPermission(SWBlogPermission.POST_EDIT_ANY)) {
            return "无权限查看历史版本";
        }
        SWBlogPostRevision rev = revisionService.selectById(revisionId);
        if (rev == null) {
            return "版本不存在";
        }
        String plain = HtmlSanitizer.clean(rev.getPostContent()).replaceAll("<[^>]+>", "\n").trim();
        return "【" + rev.getPostTitle() + " v" + rev.getVersionNo() + "】\n\n" + plain;
    }

    /** 作者本人可改自己的文章；编辑及以上可改任意文章。角色按库中最新值判断。 */
    private boolean canEditPost(SWBlogUser currentUser, SWBlogPost post) {
        if (currentUser == null || post == null) {
            return false;
        }
        SWBlogUser latest = swBlogUserService.getUserById(currentUser.getUserId());
        return latest != null && (latest.getUserId().equals(post.getPublishUserId())
                || latest.hasPermission(SWBlogPermission.POST_EDIT_ANY));
    }

    private SWBlogRole roleOf(Long userId) {
        SWBlogUser latest = swBlogUserService.getUserById(userId);
        return latest == null ? null : latest.getRole();
    }

    /** 由标题生成简单 slug；使用时间戳保证唯一，避免重复标题冲突 */
    private String buildSlug(String title) {
        String base = title.toLowerCase().replaceAll("[^a-z0-9\\u4e00-\\u9fa5]+", "-")
                .replaceAll("^-|-$", "");
        if (base.length() > 60) {
            base = base.substring(0, 60);
        }
        return (base.isEmpty() ? "post" : base) + "-" + System.currentTimeMillis();
    }

    private Date parseScheduled(String text) {
        if (!StringUtils.hasLength(text)) {
            return null;
        }
        try {
            return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm").parse(text.trim());
        } catch (ParseException e) {
            return null;
        }
    }

    private String swBlogUserSafeName(Long userId) {
        try {
            SWBlogUser u = swBlogUserService.getUserById(userId);
            return u == null ? "软件协会" : u.getNickName();
        } catch (Exception e) {
            return "软件协会";
        }
    }

    private static int parseInt(String raw, int fallback) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    /** 简单 JSON 字符串转义 */
    private static String json(String s) {
        if (s == null) {
            s = "";
        }
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r") + "\"";
    }
}
