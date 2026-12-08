/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.controller.rest;

import com.sw.blog.common.Constants;
import com.sw.blog.common.SWBlogRole;
import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogTitle;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogAuditLogService;
import com.sw.blog.service.SWBlogPostCommentService;
import com.sw.blog.service.SWBlogPostService;
import com.sw.blog.service.SWBlogReactionService;
import com.sw.blog.service.SWBlogUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class SWBlogAdminController {

    @Autowired
    SWBlogUserService swBlogUserService;

    @Autowired
    SWBlogPostService swBlogPostService;

    @Autowired
    SWBlogPostCommentService commentService;

    @Autowired
    SWBlogReactionService swBlogReactionService;

    @Autowired
    SWBlogAuditLogService auditLogService;

    /**
     * v3.0.0 统一账号 + 分级：编辑及以上用前台同一账号登录后直达控制台；
     * 低等级账号看到 403；未登录先去统一登录页。
     */
    @RequestMapping({"/toAdmin", "/", "admin", "tologin"})
    public String toAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        SWBlogUser user = session == null
                ? null : (SWBlogUser) session.getAttribute(Constants.USER_SESSION_KEY);
        if (user == null) {
            return "redirect:/login?redirect=/admin/toindex";
        }
        SWBlogUser latest = swBlogUserService.getUserById(user.getUserId());
        if (latest != null && latest.canEnterAdmin()) {
            session.setAttribute(Constants.USER_SESSION_KEY, latest);
            return "redirect:/admin/toindex";
        }
        return "error/error_403";
    }

    /** 兼容旧地址：独立后台登录已并入前台统一登录 */
    @RequestMapping("/login")
    public String legacyLogin() {
        return "redirect:/admin/toAdmin";
    }

    @RequestMapping("/toindex")
    public String toindex(Model model, HttpServletRequest request) {
        List<SWBlogUser> allUser = swBlogUserService.getAllUser();
        List<SWBlogPost> allPost = swBlogPostService.getAllPost();
        List<SWBlogPost> pendingPosts = new ArrayList<>();
        for (SWBlogPost swBlogPost : allPost) {
            Byte postStatus = swBlogPost.getPostStatus();
            if (postStatus != null && postStatus == 0) {
                pendingPosts.add(swBlogPost);
            }
        }
        List<SWBlogPost> recentPosts = new ArrayList<>(allPost.subList(0, Math.min(6, allPost.size())));
        List<SWBlogTitle> allTitle = swBlogPostService.getAllTitle();
        model.addAttribute("UserNum", allUser.size());
        model.addAttribute("PostNum", allPost.size());
        model.addAttribute("CTNum", commentService.getNumComment());
        model.addAttribute("PendingNum", pendingPosts.size());
        model.addAttribute("LikeNum", swBlogReactionService.countAll(SWBlogReactionService.POST_LIKE));
        model.addAttribute("ShareNum", swBlogReactionService.countAll(SWBlogReactionService.POST_SHARE));
        model.addAttribute("allPost", pendingPosts);
        model.addAttribute("recentPosts", recentPosts);
        model.addAttribute("allTitle", allTitle);
        SWBlogUser currentAdmin = (SWBlogUser) request.getSession().getAttribute(Constants.USER_SESSION_KEY);
        model.addAttribute("adminName", currentAdmin == null ? "" : currentAdmin.getNickName());
        return "admin/index_v1";
    }

    /** 后台退出即全站退出：统一账号只有一个会话 */
    @RequestMapping("/logout")
    public String adminLogout() {
        return "redirect:/logout";
    }

    /** 常用功能：一键通过全部待审文章（编辑及以上） */
    @RequestMapping("/approveAll")
    public String approveAll(HttpServletRequest request) {
        int count = 0;
        for (SWBlogPost post : swBlogPostService.getAllPost()) {
            if (post.getPostStatus() != null && post.getPostStatus() == 0) {
                swBlogPostService.changePostState(1, post.getPostId());
                count++;
            }
        }
        auditLogService.record(request.getSession(), ipOf(request), "post_approve_all", "post", 0L,
                "一键通过 " + count + " 篇待审文章");
        return "redirect:/admin/toindex";
    }

    @RequestMapping("/toUserAdmin/{firstUser}")
    public String toUserAdminWithData(Model model, @PathVariable("firstUser") Long firstUser,
                                      HttpServletRequest request) {
        List<SWBlogUser> allUser = swBlogUserService.getAllUser();
        SWBlogUser checked = firstUser == null ? null : swBlogUserService.getUserById(firstUser);
        fillUserAdminModel(model, allUser, checked, request);
        return "admin/clients";
    }

    @RequestMapping("/toUserSearch")
    public String toUserAdmin(@RequestParam("value") String value, Model model, HttpServletRequest request) {
        // 搜索无结果时不再 allUser.get(0) 越界，模板会展示空态
        List<SWBlogUser> allUser = swBlogUserService.getUserBySearch(value);
        fillUserAdminModel(model, allUser, null, request);
        return "admin/clients";
    }

    @RequestMapping("/toUserAdmin")
    public String toUserAdmin(Model model, HttpServletRequest request) {
        List<SWBlogUser> allUser = swBlogUserService.getAllUser();
        fillUserAdminModel(model, allUser, null, request);
        return "admin/clients";
    }

    private void fillUserAdminModel(Model model, List<SWBlogUser> allUser, SWBlogUser checked,
                                    HttpServletRequest request) {
        if (allUser == null) {
            allUser = new ArrayList<>();
        }
        SWBlogUser current = (SWBlogUser) request.getSession().getAttribute(Constants.USER_SESSION_KEY);
        model.addAttribute("allUser", allUser);
        model.addAttribute("checkuser", checked != null
                ? checked
                : (allUser.isEmpty() ? null : allUser.get(0)));
        model.addAttribute("currentUser", current);
        model.addAttribute("assignableRoles", current == null ? new ArrayList<SWBlogRole>()
                : current.getRole().assignableRoles());
        model.addAttribute("roles", SWBlogRole.values());
    }

    @RequestMapping("/toBlogs")
    public String toBlogs(Model model) {
        model.addAttribute("allPost", swBlogPostService.getAllPost());
        return "admin/blog";
    }

    @RequestMapping("/changPostOne/{pid}")
    public String changPostOne(@PathVariable("pid") Long pid, HttpServletRequest request) {
        swBlogPostService.changePostState(1, pid);
        auditLogService.record(request.getSession(), ipOf(request), "post_approve", "post", pid, "审核通过");
        return "redirect:/admin/toBlogs";
    }

    @RequestMapping("/changPostTwo/{pid}")
    public String changPostTwo(@PathVariable("pid") Long pid, HttpServletRequest request) {
        swBlogPostService.changePostState(2, pid);
        auditLogService.record(request.getSession(), ipOf(request), "post_reject", "post", pid, "审核驳回");
        return "redirect:/admin/toBlogs";
    }

    @RequestMapping("/toBlogsSet")
    public String toBlogsSet(Model model) {
        model.addAttribute("allTitle", swBlogPostService.getAllTitle());
        return "admin/blogset";
    }

    @RequestMapping("/addTitle")
    public String addTitle(SWBlogTitle swBlogTitle, HttpServletRequest request) {
        swBlogPostService.addtitle(swBlogTitle);
        auditLogService.record(request.getSession(), ipOf(request), "title_add", "title", 0L,
                "发布公告「" + (swBlogTitle.getTitle() == null ? "" : swBlogTitle.getTitle()) + "」");
        return "redirect:/admin/toBlogsSet";
    }

    @RequestMapping("/delTile/{tid}")
    public String delTile(@PathVariable("tid") Integer tid, HttpServletRequest request) {
        swBlogPostService.deltitle(tid);
        auditLogService.record(request.getSession(), ipOf(request), "title_delete", "title", tid.longValue(), "删除公告");
        return "redirect:/admin/toBlogsSet";
    }

    /** 禁言 / 解禁切换（0 ↔ 1）；封禁状态请用 /changeUserStatus/{uid}/{state}。 */
    @RequestMapping("/changeUserState/{uid}")
    public String changeUserState(@PathVariable("uid") Long uid, HttpServletRequest request) {
        SWBlogUser target = swBlogUserService.getUserById(uid);
        if (target == null) {
            return "redirect:/admin/toUserAdmin";
        }
        int status = (target.getUserStatus() != null && target.getUserStatus() == 0) ? 1 : 0;
        swBlogUserService.changeUserStatus(request.getSession(), uid, status, ipOf(request));
        return "redirect:/admin/toUserAdmin/" + uid;
    }

    /** 设置具体状态：0 正常 / 1 禁言 / 2 封禁。 */
    @RequestMapping("/changeUserStatus/{uid}/{state}")
    public String changeUserStatus(@PathVariable("uid") Long uid, @PathVariable("state") int state,
                                   HttpServletRequest request) {
        swBlogUserService.changeUserStatus(request.getSession(), uid, state, ipOf(request));
        return "redirect:/admin/toUserAdmin/" + uid;
    }

    /** 角色分配：只能分配低于自己的角色，管理级角色仅站长可授予。 */
    @RequestMapping("/changeUserRole/{uid}")
    public String changeUserRole(@PathVariable("uid") Long uid,
                                 @RequestParam("userRole") Byte userRole,
                                 HttpServletRequest request) {
        swBlogUserService.changeUserRole(request.getSession(), uid, userRole, ipOf(request));
        return "redirect:/admin/toUserAdmin/" + uid;
    }

    @RequestMapping("/deluser/{uid}")
    public String deluser(@PathVariable("uid") Long uid, HttpServletRequest request) {
        swBlogUserService.delUser(request.getSession(), uid, ipOf(request));
        return "redirect:/admin/toUserAdmin";
    }

    /** 操作审计日志（管理员及以上）。 */
    @RequestMapping("/auditLog")
    public String auditLog(Model model) {
        model.addAttribute("logs", auditLogService.getRecent(100));
        return "admin/audit";
    }

    private String ipOf(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip.length() > 60 ? ip.substring(0, 60) : ip;
    }
}
