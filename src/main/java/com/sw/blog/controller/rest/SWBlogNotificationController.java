package com.sw.blog.controller.rest;

import com.sw.blog.common.Constants;
import com.sw.blog.entity.SWBlogNotification;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogNotificationService;
import com.sw.blog.util.Result;
import com.sw.blog.util.ResultGenerator;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 站内通知（v2.8.0）：审核通过 / 帖子被评论 / 评论被回复。
 */
@Controller
public class SWBlogNotificationController {

    @Resource
    private SWBlogNotificationService notificationService;

    private static final int LIST_LIMIT = 20;

    private SWBlogUser currentUser(HttpSession session) {
        return (SWBlogUser) session.getAttribute(Constants.USER_SESSION_KEY);
    }

    private String buildLink(SWBlogNotification n) {
        if (SWBlogNotificationService.TYPE_FOLLOW.equals(n.getType())) {
            return "/userCenter/" + n.getSenderId();
        }
        if (n.getPostId() == null || n.getPostId() <= 0) {
            return "/";
        }
        if (SWBlogNotificationService.TYPE_COMMENT_REPLY.equals(n.getType())
                && n.getCommentId() != null && n.getCommentId() > 0) {
            return "/detail/" + n.getPostId() + "#item-" + n.getCommentId();
        }
        return "/detail/" + n.getPostId() + "#comments";
    }

    @GetMapping("/notification/unreadCount")
    @ResponseBody
    public Result unreadCount(HttpSession session) {
        SWBlogUser user = currentUser(session);
        if (user == null) {
            return ResultGenerator.genFailResult("未登录");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("count", notificationService.countUnread(user.getUserId()));
        return ResultGenerator.genSuccessResult(data);
    }

    @GetMapping("/notification/list")
    @ResponseBody
    public Result list(HttpSession session) {
        SWBlogUser user = currentUser(session);
        if (user == null) {
            return ResultGenerator.genFailResult("未登录");
        }
        List<SWBlogNotification> records = notificationService.listForReceiver(user.getUserId(), LIST_LIMIT);
        List<Map<String, Object>> data = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        for (SWBlogNotification n : records) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", n.getNotificationId());
            item.put("type", n.getType());
            item.put("senderNickName", n.getSenderNickName() == null ? "系统" : n.getSenderNickName());
            item.put("senderHeadImgUrl", n.getSenderHeadImgUrl());
            item.put("postTitle", n.getPostTitle());
            item.put("content", n.getContent());
            item.put("link", buildLink(n));
            item.put("read", n.getReadStatus() != null && n.getReadStatus() == 1);
            item.put("time", n.getCreateTime() == null ? "" : sdf.format(n.getCreateTime()));
            data.add(item);
        }
        return ResultGenerator.genSuccessResult(data);
    }

    /** v3.4.0 分页通知列表：page 从 1 开始；archived 0=收件箱 1=归档。 */
    @GetMapping("/notification/page")
    @ResponseBody
    public Result page(@RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
                       @RequestParam(value = "archived", required = false) Integer archived,
                       HttpSession session) {
        SWBlogUser user = currentUser(session);
        if (user == null) {
            return ResultGenerator.genFailResult("未登录");
        }
        int pageNo = page == null || page < 1 ? 1 : page;
        int limit = 10;
        int offset = (pageNo - 1) * limit;
        int total = notificationService.countForReceiver(user.getUserId(), archived);
        List<SWBlogNotification> records = notificationService.pageForReceiver(user.getUserId(), archived, offset, limit);
        List<Map<String, Object>> data = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        for (SWBlogNotification n : records) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", n.getNotificationId());
            item.put("type", n.getType());
            item.put("senderNickName", n.getSenderNickName() == null ? "系统" : n.getSenderNickName());
            item.put("senderHeadImgUrl", n.getSenderHeadImgUrl());
            item.put("postTitle", n.getPostTitle());
            item.put("content", n.getContent());
            item.put("link", buildLink(n));
            item.put("read", n.getReadStatus() != null && n.getReadStatus() == 1);
            item.put("time", n.getCreateTime() == null ? "" : sdf.format(n.getCreateTime()));
            data.add(item);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("list", data);
        result.put("total", total);
        result.put("page", pageNo);
        result.put("hasMore", offset + data.size() < total);
        return ResultGenerator.genSuccessResult(result);
    }

    @PostMapping("/notification/archive/{id}")
    @ResponseBody
    public Result archive(@PathVariable("id") Long id, HttpSession session) {
        SWBlogUser user = currentUser(session);
        if (user == null) {
            return ResultGenerator.genFailResult("未登录");
        }
        notificationService.setArchived(id, user.getUserId(), 1);
        return ResultGenerator.genSuccessResult();
    }

    @PostMapping("/notification/unarchive/{id}")
    @ResponseBody
    public Result unarchive(@PathVariable("id") Long id, HttpSession session) {
        SWBlogUser user = currentUser(session);
        if (user == null) {
            return ResultGenerator.genFailResult("未登录");
        }
        notificationService.setArchived(id, user.getUserId(), 0);
        return ResultGenerator.genSuccessResult();
    }

    @PostMapping("/notification/delete/{id}")
    @ResponseBody
    public Result deleteOne(@PathVariable("id") Long id, HttpSession session) {
        SWBlogUser user = currentUser(session);
        if (user == null) {
            return ResultGenerator.genFailResult("未登录");
        }
        notificationService.deleteOne(id, user.getUserId());
        return ResultGenerator.genSuccessResult();
    }

    @PostMapping("/notification/clearArchived")
    @ResponseBody
    public Result clearArchived(HttpSession session) {
        SWBlogUser user = currentUser(session);
        if (user == null) {
            return ResultGenerator.genFailResult("未登录");
        }
        int rows = notificationService.deleteArchived(user.getUserId());
        Map<String, Object> data = new HashMap<>();
        data.put("deleted", rows);
        return ResultGenerator.genSuccessResult(data);
    }

    @PostMapping("/notification/readAll")
    @ResponseBody
    public Result readAll(HttpSession session) {
        SWBlogUser user = currentUser(session);
        if (user == null) {
            return ResultGenerator.genFailResult("未登录");
        }
        notificationService.markAllRead(user.getUserId());
        return ResultGenerator.genSuccessResult();
    }

    @PostMapping("/notification/read/{id}")
    @ResponseBody
    public Result readOne(@PathVariable("id") Long id, HttpSession session) {
        SWBlogUser user = currentUser(session);
        if (user == null) {
            return ResultGenerator.genFailResult("未登录");
        }
        notificationService.markRead(id, user.getUserId());
        return ResultGenerator.genSuccessResult();
    }
}
