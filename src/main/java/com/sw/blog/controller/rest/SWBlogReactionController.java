package com.sw.blog.controller.rest;

import com.sw.blog.common.Constants;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogReactionService;
import com.sw.blog.util.Result;
import com.sw.blog.util.ResultGenerator;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.Map;

/**
 * 帖子点赞 / 分享、评论点赞（v2.0.0）
 */
@Controller
public class SWBlogReactionController {

    @Resource
    private SWBlogReactionService swBlogReactionService;

    @PostMapping("/like/{targetType}/{targetId}")
    @ResponseBody
    public Result like(@PathVariable("targetType") String targetType,
                       @PathVariable("targetId") Long targetId,
                       HttpSession httpSession) {
        SWBlogUser user = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        if (user == null) {
            return ResultGenerator.genFailResult("请先登录后再点赞");
        }
        if (swBlogReactionService.resolveType(targetType) == null || targetId == null || targetId < 0) {
            return ResultGenerator.genFailResult("互动目标参数错误");
        }
        try {
            Map<String, Object> data = swBlogReactionService.toggleLike(targetType, targetId, user.getUserId());
            return ResultGenerator.genSuccessResult(data);
        } catch (Exception e) {
            return ResultGenerator.genFailResult("操作失败，请稍后重试");
        }
    }

    @PostMapping("/share/{postId}")
    @ResponseBody
    public Result share(@PathVariable("postId") Long postId, HttpSession httpSession) {
        SWBlogUser user = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        if (user == null) {
            return ResultGenerator.genFailResult("请先登录后再分享");
        }
        if (postId == null || postId < 0) {
            return ResultGenerator.genFailResult("postId参数错误");
        }
        long count = swBlogReactionService.addShare(postId, user.getUserId());
        return ResultGenerator.genSuccessResult(count);
    }
}
