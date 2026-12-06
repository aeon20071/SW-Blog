package com.sw.blog.controller.rest;


import com.sw.blog.common.Constants;
import com.sw.blog.entity.Admin;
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

    @RequestMapping({"/toAdmin", "/", "admin", "tologin"})
    public String toAdmin(HttpServletRequest request) {
        // 已登录后台就直接进控制台，避免重复登录
        if (request.getSession(false) != null
                && request.getSession(false).getAttribute(Constants.ADMIN_SESSION_KEY) != null) {
            return "redirect:/admin/toindex";
        }
        return "admin/login";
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
        model.addAttribute("adminName", request.getSession().getAttribute(Constants.ADMIN_SESSION_KEY));
        return "admin/index_v1";
    }

    @RequestMapping("/login")
    public String login(Admin admin, Model model, HttpServletRequest request) {
        String aname = admin.getAname();
        String apwd = admin.getApwd();
        if (aname != null && !aname.equals("")) {
            Admin admin1 = swBlogUserService.getAdmin(aname);
            if (admin1 != null) {
                if (admin1.getApwd().equals(apwd)) {
                    request.getSession().setAttribute(Constants.ADMIN_SESSION_KEY, aname);
                    return "redirect:/admin/toindex";
                }
                model.addAttribute("msg", "密码错误");
                return "admin/login";
            }
        }
        model.addAttribute("msg", "账号有误");
        return "admin/login";
    }

    @RequestMapping("/logout")
    public String adminLogout(HttpServletRequest request) {
        if (request.getSession(false) != null) {
            request.getSession(false).removeAttribute(Constants.ADMIN_SESSION_KEY);
        }
        return "redirect:/admin/toAdmin";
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
