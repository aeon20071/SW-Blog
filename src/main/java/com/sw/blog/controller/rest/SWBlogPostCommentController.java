package com.sw.blog.controller.rest;

import com.sw.blog.common.Constants;
import com.sw.blog.common.ServiceResultEnum;
import com.sw.blog.entity.SWBlogPostComment;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogPostCommentService;
import com.sw.blog.util.Result;
import com.sw.blog.util.ResultGenerator;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

@Controller
public class SWBlogPostCommentController {

    @Resource
    private SWBlogPostCommentService swBlogPostCommentService;

    @PostMapping("/replyPost")
    @ResponseBody
    public Result replyPost(@RequestParam("postId") Long postId,
                            @RequestParam(value = "parentCommentUserId", required = false) Long parentCommentUserId,
                            @RequestParam("commentBody") String commentBody,
                            @RequestParam("verifyCode") String verifyCode,
                            HttpSession httpSession) {
        if (null == postId || postId < 0) {
            return ResultGenerator.genFailResult("postId参数错误");
        }
        if (!StringUtils.hasLength(commentBody)) {
            return ResultGenerator.genFailResult("commentBody参数错误");
        }
        if (commentBody.trim().length() > 200) {
            return ResultGenerator.genFailResult("评论内容过长");
        }
        Object savedCode = httpSession.getAttribute(Constants.VERIFY_CODE_KEY);
        if (!(savedCode instanceof String) || !verifyCode.trim().equalsIgnoreCase((String) savedCode)) {
            return ResultGenerator.genFailResult(ServiceResultEnum.LOGIN_VERIFY_CODE_ERROR.getResult());
        }
        SWBlogUser swBlogUser = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);

        SWBlogPostComment swBlogPostComment = new SWBlogPostComment();
        swBlogPostComment.setCommentBody(commentBody);
        swBlogPostComment.setCommentUserId(swBlogUser.getUserId());
        swBlogPostComment.setParentCommentUserId(parentCommentUserId);
        swBlogPostComment.setPostId(postId);

        if (swBlogPostCommentService.addPostComment(swBlogPostComment)) {
            httpSession.removeAttribute(Constants.VERIFY_CODE_KEY);
            return ResultGenerator.genSuccessResult();
        } else {
            return ResultGenerator.genFailResult("请求失败，请检查参数及账号是否有操作权限");
        }
    }


    @PostMapping("/delReply/{commentId}")
    @ResponseBody
    public Result delReply(@PathVariable("commentId") Long commentId,
                           HttpSession httpSession) {

        if (null == commentId || commentId < 0) {
            return ResultGenerator.genFailResult("commentId参数错误");
        }

        SWBlogUser swBlogUser = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);

        if (swBlogPostCommentService.delPostComment(commentId,swBlogUser.getUserId())) {
            return ResultGenerator.genSuccessResult();
        } else {
            return ResultGenerator.genFailResult("请求失败，请检查参数及账号是否有操作权限");
        }
    }
}
