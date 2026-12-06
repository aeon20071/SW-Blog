package com.my.bbs.controller.rest;


import com.my.bbs.common.Constants;
import com.my.bbs.entity.Admin;
import com.my.bbs.entity.BBSPost;
import com.my.bbs.entity.BBSTitle;
import com.my.bbs.entity.BBSUser;
import com.my.bbs.service.BBSPostCommentService;
import com.my.bbs.service.BBSPostService;
import com.my.bbs.service.BBSReactionService;
import com.my.bbs.service.BBSUserService;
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
public class BBSAdminController {
    @Autowired
    BBSUserService bbsUserService;

    @Autowired
    BBSPostService bbsPostService;

    @Autowired
    BBSPostCommentService commentService;

    @Autowired
    BBSReactionService bbsReactionService;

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
        List<BBSUser> allUser = bbsUserService.getAllUser();
        List<BBSPost> allPost = bbsPostService.getAllPost();
        List<BBSPost> pendingPosts = new ArrayList<>();
        for (BBSPost bbsPost : allPost) {
            Byte postStatus = bbsPost.getPostStatus();
            if (postStatus != null && postStatus == 0) {
                pendingPosts.add(bbsPost);
            }
        }
        List<BBSPost> recentPosts = new ArrayList<>(allPost.subList(0, Math.min(6, allPost.size())));
        List<BBSTitle> allTitle = bbsPostService.getAllTitle();
        model.addAttribute("UserNum", allUser.size());
        model.addAttribute("PostNum", allPost.size());
        model.addAttribute("CTNum", commentService.getNumComment());
        model.addAttribute("PendingNum", pendingPosts.size());
        model.addAttribute("LikeNum", bbsReactionService.countAll(BBSReactionService.POST_LIKE));
        model.addAttribute("ShareNum", bbsReactionService.countAll(BBSReactionService.POST_SHARE));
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
            Admin admin1 = bbsUserService.getAdmin(aname);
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
        for (BBSPost post : bbsPostService.getAllPost()) {
            if (post.getPostStatus() != null && post.getPostStatus() == 0) {
                bbsPostService.changePostState(1, post.getPostId());
            }
        }
        return "redirect:/admin/toindex";
    }
    @RequestMapping("/toUserAdmin/{firstUser}")
    public String toUserAdminWithData(Model model, @PathVariable("firstUser") Long firstUser) {
        List<BBSUser> allUser = bbsUserService.getAllUser();
        BBSUser checked = firstUser == null ? null : bbsUserService.getUserById(firstUser);
        fillUserAdminModel(model, allUser, checked);
        return "admin/clients";
    }

    @RequestMapping("/toUserSearch")
    public String toUserAdmin(@RequestParam("value") String value, Model model) {
        // v2.1.0：搜索无结果时不再 allUser.get(0) 越界，模板会展示空态
        List<BBSUser> allUser = bbsUserService.getUserBySearch(value);
        fillUserAdminModel(model, allUser, null);
        return "admin/clients";
    }

    @RequestMapping("/toUserAdmin")
    public String toUserAdmin(Model model) {
        List<BBSUser> allUser = bbsUserService.getAllUser();
        fillUserAdminModel(model, allUser, null);
        return "admin/clients";
    }

    private void fillUserAdminModel(Model model, List<BBSUser> allUser, BBSUser checked) {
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
        model.addAttribute("allPost", bbsPostService.getAllPost());
        return "admin/blog";
    }

    @RequestMapping("/changPostOne/{pid}")
    public String changPostOne(@PathVariable("pid")Long pid){
        bbsPostService.changePostState( 1,pid);
        return "redirect:/admin/toBlogs";
    }
    @RequestMapping("/changPostTwo/{pid}")
    public String changPostTwo(@PathVariable("pid")Long pid){
        bbsPostService.changePostState( 2,pid);
        return "redirect:/admin/toBlogs";
    }
    @RequestMapping("/toBlogsSet")
    public String toBlogsSet(Model model){
        List<BBSTitle> allTitle = bbsPostService.getAllTitle();
        model.addAttribute("allTitle",allTitle);
        return "admin/blogset";
    }
    @RequestMapping("/addTitle")
    public String addTitle(BBSTitle bbsTitle){
        bbsPostService.addtitle(bbsTitle);
        return "redirect:/admin/toBlogsSet";
    }
    @RequestMapping("/delTile/{tid}")
    public String delTile(@PathVariable("tid")Integer tid){
        bbsPostService.deltitle(tid);
        return "redirect:/admin/toBlogsSet";
    }
    @RequestMapping("/changeUserState/{uid}")
    public String changeUserState(@PathVariable("uid")Long uid){
        bbsUserService.changeUserState(uid);
        return "redirect:/admin/toUserAdmin";
    }
    @RequestMapping("/deluser/{uid}")
    public String deluser(@PathVariable("uid")Long uid){
        bbsUserService.delUser(uid);
        return "redirect:/admin/toUserAdmin";
    }






}
