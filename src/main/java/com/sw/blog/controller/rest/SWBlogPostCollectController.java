package com.sw.blog.controller.rest;

import com.sw.blog.common.Constants;
import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogPostCategoryService;
import com.sw.blog.service.SWBlogPostCollectService;
import com.sw.blog.service.SWBlogPostService;
import com.sw.blog.service.SWBlogUserService;
import com.sw.blog.util.Result;
import com.sw.blog.util.ResultGenerator;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

@Controller
public class SWBlogPostCollectController {

    @Resource
    private SWBlogPostCollectService swBlogPostCollectService;

    @PostMapping("/addCollect/{postId}")
    @ResponseBody
    public Result addCollect(@PathVariable("postId") Long postId,
                             HttpSession httpSession) {
        if (null == postId || postId < 0) {
            return ResultGenerator.genFailResult("postId参数错误");
        }
        SWBlogUser swBlogUser = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        if (swBlogPostCollectService.addCollectRecord(swBlogUser.getUserId(), postId)) {
            return ResultGenerator.genSuccessResult();
        } else {
            return ResultGenerator.genFailResult("请求失败，请检查参数及账号是否有操作权限");
        }
    }

    @PostMapping("/delCollect/{postId}")
    @ResponseBody
    public Result delCollect(@PathVariable("postId") Long postId,
                             HttpSession httpSession) {
        if (null == postId || postId < 0) {
            return ResultGenerator.genFailResult("postId参数错误");
        }
        SWBlogUser swBlogUser = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        if (swBlogPostCollectService.deleteCollectRecord(swBlogUser.getUserId(), postId)) {
            return ResultGenerator.genSuccessResult();
        } else {
            return ResultGenerator.genFailResult("请求失败，请检查参数及账号是否有操作权限");
        }
    }
}
