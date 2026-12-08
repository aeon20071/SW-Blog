package com.sw.blog.controller.rest;

import com.sw.blog.common.Constants;
import com.sw.blog.common.ServiceResultEnum;
import com.sw.blog.common.SWBlogPermission;
import com.sw.blog.common.SWBlogRole;
import com.sw.blog.entity.SWBlogCommentListEntity;
import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogPostCategory;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.*;
import com.sw.blog.util.HtmlSanitizer;
import com.sw.blog.util.PageResult;
import com.sw.blog.util.Result;
import com.sw.blog.util.ResultGenerator;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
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

    @GetMapping("detail/{postId}")
    public String postDetail(HttpServletRequest request, @PathVariable(value = "postId") Long postId,
                             @RequestParam(value = "commentPage", required = false, defaultValue = "1") Integer commentPage) {
        List<SWBlogPostCategory> swBlogPostCategories = swBlogPostCategoryService.getSWBlogPostCategories();
        if (CollectionUtils.isEmpty(swBlogPostCategories)) {
            return "error/error_404";
        }
        //将分类数据封装到request域中
        request.setAttribute("swBlogPostCategories", swBlogPostCategories);

        // 帖子内容
        SWBlogPost swBlogPost = swBlogPostService.getSWBlogPostForDetail(postId);
        if (swBlogPost == null) {
            return "error/error_404";
        }
        // v3.1.0 纵深防御：历史正文也按当前白名单再清洗一次后才渲染
        swBlogPost.setPostContent(HtmlSanitizer.clean(swBlogPost.getPostContent()));
        request.setAttribute("swBlogPost", swBlogPost);
        // 发帖用户信息
        SWBlogUser swBlogUser = swBlogUserService.getUserById(swBlogPost.getPublishUserId());
        if (swBlogUser == null) {
            return "error/error_404";
        }
        request.setAttribute("swBlogUser", swBlogUser);

        // 是否收藏了本贴
        SWBlogUser currentUser = (SWBlogUser) request.getSession().getAttribute(Constants.USER_SESSION_KEY);
        Long currentUserId = currentUser == null ? null : currentUser.getUserId();
        request.setAttribute("currentUserCollectFlag",
                currentUserId != null && swBlogPostCollectService.validUserCollect(currentUserId, postId));

        // v2.0.0 帖子点赞 / 分享数据
        request.setAttribute("currentUserLikeFlag", swBlogReactionService.hasLiked(SWBlogReactionService.POST_LIKE, postId, currentUserId));
        request.setAttribute("postLikeCount", swBlogReactionService.count(SWBlogReactionService.POST_LIKE, postId));
        request.setAttribute("postShareCount", swBlogReactionService.count(SWBlogReactionService.POST_SHARE, postId));

        // 本周热议的帖子
        request.setAttribute("hotTopicSWBlogPostList", swBlogPostService.getHotTopicSWBlogPostList());
        request.setAttribute("allTitle",swBlogPostService.getAllTitle());
        // 评论数据
        PageResult commentsPage = swBlogPostCommentService.getCommentsByPostId(postId, commentPage);
        // v2.0.0 批量补齐评论点赞数与当前用户点赞状态，避免逐条查库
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
            }
        }
        request.setAttribute("commentsPage", commentsPage);

        return "jie/detail";
    }

    @GetMapping("editPostPage/{postId}")
    public String editPostPage(HttpServletRequest request, @PathVariable(value = "postId") Long postId) {
        SWBlogUser swBlogUser = (SWBlogUser) request.getSession().getAttribute(Constants.USER_SESSION_KEY);
        List<SWBlogPostCategory> swBlogPostCategories = swBlogPostCategoryService.getSWBlogPostCategories();
        if (CollectionUtils.isEmpty(swBlogPostCategories)) {
            return "error/error_404";
        }
        //将分类数据封装到request域中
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
        return "jie/edit";
    }

    @GetMapping("/addPostPage")
    public String addPostPage(HttpServletRequest request) {
        List<SWBlogPostCategory> swBlogPostCategories = swBlogPostCategoryService.getSWBlogPostCategories();
        if (CollectionUtils.isEmpty(swBlogPostCategories)) {
            return "error/error_404";
        }
        //将分类数据封装到request域中
        request.setAttribute("swBlogPostCategories", swBlogPostCategories);
        return "jie/add";
    }

    @PostMapping("/addPost")
    @ResponseBody
    public Result addPost(@RequestParam("postTitle") String postTitle,
                          @RequestParam("postCategoryId") Integer postCategoryId,
                          @RequestParam("postContent") String postContent,
                          @RequestParam("verifyCode") String verifyCode,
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
        // v3.1.0：入库前按白名单清洗，禁止存储型 XSS
        String safeContent = HtmlSanitizer.clean(postContent);
        if (!StringUtils.hasLength(safeContent)) {
            return ResultGenerator.genFailResult("正文内容不合法");
        }
        SWBlogUser swBlogUser = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        SWBlogPost swBlogPost = new SWBlogPost();
        swBlogPost.setPublishUserId(swBlogUser.getUserId());
        swBlogPost.setPostTitle(postTitle);
        swBlogPost.setPostContent(safeContent);
        swBlogPost.setPostCategoryId(postCategoryId);
        swBlogPost.setPostCategoryName(swBlogPostCategory.getCategoryName());
        // v3.0.0：认证作者及以上免审直接发布，会员投稿仍需后台审核
        SWBlogRole fresh = roleOf(swBlogUser.getUserId());
        swBlogPost.setPostStatus((byte) (fresh != null
                && fresh.atLeast(SWBlogRole.AUTHOR) ? 1 : 0));
        if (swBlogPostService.savePost(swBlogPost) > 0) {
            httpSession.removeAttribute(Constants.VERIFY_CODE_KEY);//清空session中的验证码信息
            return ResultGenerator.genSuccessResult();
        } else {
            return ResultGenerator.genFailResult("请求失败，请检查参数及账号是否有操作权限");
        }
    }

    @PostMapping("/delPost/{postId}")
    @ResponseBody
    public Result delPost(@PathVariable("postId") Long postId,
                          HttpSession httpSession) {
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
        String safeContent = HtmlSanitizer.clean(postContent);
        if (!StringUtils.hasLength(safeContent)) {
            return ResultGenerator.genFailResult("正文内容不合法");
        }
        temp.setPostTitle(postTitle);
        temp.setPostContent(safeContent);
        temp.setPostCategoryId(postCategoryId);
        temp.setPostCategoryName(swBlogPostCategory.getCategoryName());
        temp.setLastUpdateTime(new Date());
        if (swBlogPostService.updateSWBlogPost(temp) > 0) {
            httpSession.removeAttribute(Constants.VERIFY_CODE_KEY);//清空session中的验证码信息
            return ResultGenerator.genSuccessResult();
        } else {
            return ResultGenerator.genFailResult("请求失败，请检查参数及账号是否有操作权限");
        }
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

    /** 发帖权限按库中最新角色判断，防止会话里的旧等级越权。 */
    private SWBlogRole roleOf(Long userId) {
        SWBlogUser latest = swBlogUserService.getUserById(userId);
        return latest == null ? null : latest.getRole();
    }
}
