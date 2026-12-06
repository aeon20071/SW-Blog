package com.my.bbs.controller.rest;

import com.my.bbs.common.Constants;
import com.my.bbs.entity.BBSUser;
import com.my.bbs.service.BBSReactionService;
import com.my.bbs.util.Result;
import com.my.bbs.util.ResultGenerator;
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
public class BBSReactionController {

    @Resource
    private BBSReactionService bbsReactionService;

    @PostMapping("/like/{targetType}/{targetId}")
    @ResponseBody
    public Result like(@PathVariable("targetType") String targetType,
                       @PathVariable("targetId") Long targetId,
                       HttpSession httpSession) {
        BBSUser user = (BBSUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        if (user == null) {
            return ResultGenerator.genFailResult("请先登录后再点赞");
        }
        if (bbsReactionService.resolveType(targetType) == null || targetId == null || targetId < 0) {
            return ResultGenerator.genFailResult("互动目标参数错误");
        }
        try {
            Map<String, Object> data = bbsReactionService.toggleLike(targetType, targetId, user.getUserId());
            return ResultGenerator.genSuccessResult(data);
        } catch (Exception e) {
            return ResultGenerator.genFailResult("操作失败，请稍后重试");
        }
    }

    @PostMapping("/share/{postId}")
    @ResponseBody
    public Result share(@PathVariable("postId") Long postId, HttpSession httpSession) {
        BBSUser user = (BBSUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        if (user == null) {
            return ResultGenerator.genFailResult("请先登录后再分享");
        }
        if (postId == null || postId < 0) {
            return ResultGenerator.genFailResult("postId参数错误");
        }
        long count = bbsReactionService.addShare(postId, user.getUserId());
        return ResultGenerator.genSuccessResult(count);
    }
}
