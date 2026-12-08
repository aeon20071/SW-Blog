/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.controller.rest;

import com.sw.blog.service.SWBlogSubscriptionService;
import com.sw.blog.util.Result;
import com.sw.blog.util.ResultGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;

/** 读者邮件订阅（v3.7.0 P1）：订阅 / 确认 / 一键退订。 */
@Controller
public class SWBlogSubscriptionController {

    @Autowired
    private SWBlogSubscriptionService subscriptionService;

    @GetMapping("/subscribe")
    public String subscribePage(Model model,
                                @RequestParam(value = "confirmed", required = false) String confirmed,
                                @RequestParam(value = "unsubscribed", required = false) String unsubscribed) {
        model.addAttribute("enabled", subscriptionService.isEnabled());
        // v3.8.1：仅在参数出现时写入状态。此前无条件写 false，导致普通访问时
        // “确认链接无效”“退订链接无效”“订阅未开启”三条错误提示同时显示。
        if (confirmed != null) {
            model.addAttribute("confirmed", "1".equals(confirmed));
        }
        if (unsubscribed != null) {
            model.addAttribute("unsubscribed", "1".equals(unsubscribed));
        }
        return "subscribe";
    }

    /** 提交订阅：发确认邮件（双重确认，防滥用） */
    @PostMapping("/subscribe")
    @ResponseBody
    public Result subscribe(@RequestParam("email") String email, HttpSession session) {
        if (!subscriptionService.isEnabled()) {
            return ResultGenerator.genFailResult("站点暂未开启邮件订阅");
        }
        SWBlogSubscriptionService.SubscribeResult result = subscriptionService.subscribe(email);
        switch (result) {
            case SUCCESS:
                return ResultGenerator.genSuccessResult("确认邮件已发送，请查收邮箱完成订阅");
            case ALREADY_ACTIVE:
                return ResultGenerator.genSuccessResult("该邮箱已订阅，无需重复操作");
            case INVALID_EMAIL:
                return ResultGenerator.genFailResult("邮箱格式不正确");
            default:
                return ResultGenerator.genFailResult("订阅失败，请稍后重试");
        }
    }

    /** 确认订阅（邮件链接） */
    @GetMapping("/subscribe/confirm")
    public String confirm(@RequestParam("token") String token) {
        return "redirect:/subscribe?confirmed=" + (subscriptionService.confirm(token) ? "1" : "0");
    }

    /** 一键退订（每封邮件附带的退订链接） */
    @GetMapping("/subscribe/unsubscribe")
    public String unsubscribe(@RequestParam("token") String token) {
        return "redirect:/subscribe?unsubscribed=" + (subscriptionService.unsubscribe(token) ? "1" : "0");
    }
}
