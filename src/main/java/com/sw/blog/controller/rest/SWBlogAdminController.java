package com.sw.blog.controller.rest;


import com.sw.blog.common.Constants;
import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogTitle;
import com.sw.blog.entity.SWBlogUser;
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

    /**
     * v2.9.0 统一账号体系：后台不再有独立登录页。
     * 管理员用前台同一账号登录后直达控制台；普通会员看到 403；未登录先去统一登录页。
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
        if (latest != null && latest.isAdmin()
                && latest.getUserStatus() != null && latest.getUserStatus() == 0) {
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

    /** v2.1.0 常用功能：一键通过全部待审文章 */
    @RequestMapping("/approveAll")
    public String approveAll() {
        for (SWBlogPost post : swBlogPostService.getAllPost()) {
            if (post.getPostStatus() != null && post.getPostStatus() == 0) {
                swBlogPostService.changePostState(1, post.getPostId());
            }
        }
        return "redirect:/admin/toindex";
    }
    @RequestMapping("/toUserAdmin/{firstUser}")
    public String toUserAdminWithData(Model model, @PathVariable("firstUser") Long firstUser) {
        List<SWBlogUser> allUser = swBlogUserService.getAllUser();
        SWBlogUser checked = firstUser == null ? null : swBlogUserService.getUserById(firstUser);
        fillUserAdminModel(model, allUser, checked);
        return "admin/clients";
    }

    @RequestMapping("/toUserSearch")
    public String toUserAdmin(@RequestParam("value") String value, Model model) {
        // v2.1.0：搜索无结果时不再 allUser.get(0) 越界，模板会展示空态
        List<SWBlogUser> allUser = swBlogUserService.getUserBySearch(value);
        fillUserAdminModel(model, allUser, null);
        return "admin/clients";
    }

    @RequestMapping("/toUserAdmin")
    public String toUserAdmin(Model model) {
        List<SWBlogUser> allUser = swBlogUserService.getAllUser();
        fillUserAdminModel(model, allUser, null);
        return "admin/clients";
    }

    private void fillUserAdminModel(Model model, List<SWBlogUser> allUser, SWBlogUser checked) {
        if (allUser == null) {
            allUser = new ArrayList<>();
        }
        model.addAttribute("allUser", allUser);
        model.addAttribute("checkuser", checked != null
                ? checked
                : (allUser == null || allUser.isEmpty() ? null : allUser.get(0)));
    }

    @RequestMapping("/toBlogs")
    public String toBlogs(Model model) {
        model.addAttribute("allPost", swBlogPostService.getAllPost());
        return "admin/blog";
    }

    @RequestMapping("/changPostOne/{pid}")
    public String changPostOne(@PathVariable("pid")Long pid){
        swBlogPostService.changePostState( 1,pid);
        return "redirect:/admin/toBlogs";
    }
    @RequestMapping("/changPostTwo/{pid}")
    public String changPostTwo(@PathVariable("pid")Long pid){
        swBlogPostService.changePostState( 2,pid);
        return "redirect:/admin/toBlogs";
    }
    @RequestMapping("/toBlogsSet")
    public String toBlogsSet(Model model){
        List<SWBlogTitle> allTitle = swBlogPostService.getAllTitle();
        model.addAttribute("allTitle",allTitle);
        return "admin/blogset";
    }
    @RequestMapping("/addTitle")
    public String addTitle(SWBlogTitle swBlogTitle){
        swBlogPostService.addtitle(swBlogTitle);
        return "redirect:/admin/toBlogsSet";
    }
    @RequestMapping("/delTile/{tid}")
    public String delTile(@PathVariable("tid")Integer tid){
        swBlogPostService.deltitle(tid);
        return "redirect:/admin/toBlogsSet";
    }
    @RequestMapping("/changeUserState/{uid}")
    public String changeUserState(@PathVariable("uid")Long uid){
        swBlogUserService.changeUserState(uid);
        return "redirect:/admin/toUserAdmin";
    }
    @RequestMapping("/deluser/{uid}")
    public String deluser(@PathVariable("uid")Long uid){
        swBlogUserService.delUser(uid);
        return "redirect:/admin/toUserAdmin";
    }






}
