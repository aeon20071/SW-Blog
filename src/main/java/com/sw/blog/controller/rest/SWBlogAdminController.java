/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.controller.rest;

import com.sw.blog.common.Constants;
import com.sw.blog.common.SWBlogModerationDecision;
import com.sw.blog.common.SWBlogRole;
import com.sw.blog.entity.SWBlogCommentReport;
import com.sw.blog.entity.SWBlogModerationResult;
import com.sw.blog.entity.SWBlogModerationTarget;
import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogPostComment;
import com.sw.blog.entity.SWBlogSiteConfig;
import com.sw.blog.entity.SWBlogTitle;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogAuditLogService;
import com.sw.blog.service.SWBlogModerationService;
import com.sw.blog.service.SWBlogCommentReportService;
import com.sw.blog.service.SWBlogSiteConfigService;
import com.sw.blog.service.SWBlogPostCommentService;
import com.sw.blog.service.SWBlogPostService;
import com.sw.blog.service.SWBlogReactionService;
import com.sw.blog.service.SWBlogSubscriptionService;
import com.sw.blog.service.SWBlogUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    @Autowired
    SWBlogSiteConfigService siteConfigService;

    @Autowired
    SWBlogCommentReportService reportService;

    @Autowired
    SWBlogModerationService moderationService;

    @Autowired
    SWBlogSubscriptionService subscriptionService;

    /** v3.5.0 自动审核可配置项白名单 */
    private static final List<String> MODERATION_KEYS = Arrays.asList(
            "auto_mod_enabled", "auto_mod_post_enabled", "auto_mod_comment_enabled",
            "auto_mod_block_words", "auto_mod_reject_score", "auto_mod_pending_score",
            "auto_mod_min_post_length", "auto_mod_min_comment_length", "auto_mod_max_links",
            "auto_mod_trust_role", "auto_mod_trust_points", "auto_mod_trust_days",
            "auto_mod_reject_history");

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
        model.addAttribute("PendingComments", commentService.countPending());
        model.addAttribute("PendingReports", reportService.countPending());
        model.addAttribute("allPost", pendingPosts);
        model.addAttribute("recentPosts", recentPosts);
        model.addAttribute("allTitle", allTitle);
        SWBlogUser currentAdmin = (SWBlogUser) request.getSession().getAttribute(Constants.USER_SESSION_KEY);
        model.addAttribute("adminName", currentAdmin == null ? "" : currentAdmin.getNickName());
        return "admin/index-v1";
    }

    /** 后台退出即全站退出：统一账号只有一个会话 */
    @RequestMapping("/logout")
    public String adminLogout() {
        return "redirect:/logout";
    }

    /** 常用功能：一键通过全部待审文章（编辑及以上） */
    @PostMapping("/approveAll")
    public String approveAll(HttpServletRequest request) {
        int count = 0;
        for (SWBlogPost post : swBlogPostService.getAllPost()) {
            if (post.getPostStatus() != null && post.getPostStatus() == 0) {
                swBlogPostService.changePostState(1, post.getPostId());
                subscriptionService.notifyNewPost(post.getPostId(), post.getPostTitle(), post.getPostSummary());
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

    @PostMapping("/changPostOne/{pid}")
    public String changPostOne(@PathVariable("pid") Long pid, HttpServletRequest request) {
        swBlogPostService.changePostState(1, pid);
        SWBlogPost approved = swBlogPostService.getSWBlogPostById(pid);
        if (approved != null) {
            subscriptionService.notifyNewPost(pid, approved.getPostTitle(), approved.getPostSummary());
        }
        auditLogService.record(request.getSession(), ipOf(request), "post_approve", "post", pid, "审核通过");
        return "redirect:/admin/toBlogs";
    }

    @PostMapping("/changPostTwo/{pid}")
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

    @PostMapping("/addTitle")
    public String addTitle(SWBlogTitle swBlogTitle, HttpServletRequest request) {
        swBlogPostService.addtitle(swBlogTitle);
        auditLogService.record(request.getSession(), ipOf(request), "title_add", "title", 0L,
                "发布公告「" + (swBlogTitle.getTitle() == null ? "" : swBlogTitle.getTitle()) + "」");
        return "redirect:/admin/toBlogsSet";
    }

    @PostMapping("/delTile/{tid}")
    public String delTile(@PathVariable("tid") Integer tid, HttpServletRequest request) {
        swBlogPostService.deltitle(tid);
        auditLogService.record(request.getSession(), ipOf(request), "title_delete", "title", tid.longValue(), "删除公告");
        return "redirect:/admin/toBlogsSet";
    }

    /** 禁言 / 解禁切换（0 ↔ 1）；封禁状态请用 /changeUserStatus/{uid}/{state}。 */
    @PostMapping("/changeUserState/{uid}")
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
    @PostMapping("/changeUserStatus/{uid}/{state}")
    public String changeUserStatus(@PathVariable("uid") Long uid, @PathVariable("state") int state,
                                   HttpServletRequest request) {
        swBlogUserService.changeUserStatus(request.getSession(), uid, state, ipOf(request));
        return "redirect:/admin/toUserAdmin/" + uid;
    }

    /** 角色分配：只能分配低于自己的角色，管理级角色仅站长可授予。 */
    @PostMapping("/changeUserRole/{uid}")
    public String changeUserRole(@PathVariable("uid") Long uid,
                                 @RequestParam("userRole") Byte userRole,
                                 HttpServletRequest request) {
        swBlogUserService.changeUserRole(request.getSession(), uid, userRole, ipOf(request));
        return "redirect:/admin/toUserAdmin/" + uid;
    }

    @PostMapping("/deluser/{uid}")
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

    /** v3.2.0 评论管理：status 0待审 1通过 2垃圾；null 全部 */
    @RequestMapping("/toComments")
    public String toComments(@RequestParam(value = "status", required = false) Byte status, Model model) {
        model.addAttribute("comments", commentService.findCommentsForAdmin(status, 0, 100));
        model.addAttribute("status", status);
        model.addAttribute("pendingCount", commentService.countPending());
        return "admin/comments";
    }

    /** 评论审核：1通过 2垃圾 */
    @PostMapping("/auditComment/{commentId}/{status}")
    public String auditComment(@PathVariable("commentId") Long commentId, @PathVariable("status") Byte status,
                               HttpServletRequest request) {
        commentService.updateCommentStatus(commentId, status);
        auditLogService.record(request.getSession(), ipOf(request), "comment_audit", "comment", commentId,
                status != null && status == 1 ? "评论通过" : "评论标记垃圾");
        return "redirect:/admin/toComments?status=0";
    }

    /** v3.2.0 举报管理 */
    @RequestMapping("/toReports")
    public String toReports(@RequestParam(value = "status", required = false, defaultValue = "0") Byte status, Model model) {
        model.addAttribute("reports", reportService.findByStatus(status, 100));
        model.addAttribute("status", status);
        model.addAttribute("pendingCount", reportService.countPending());
        return "admin/reports";
    }

    /** 举报处理：1删除评论 2忽略 */
    @PostMapping("/handleReport/{reportId}/{status}")
    public String handleReport(@PathVariable("reportId") Long reportId, @PathVariable("status") Byte status,
                               HttpServletRequest request) {
        reportService.handle(reportId, status);
        auditLogService.record(request.getSession(), ipOf(request), "report_handle", "report", reportId,
                status != null && status == 1 ? "举报处理（删除评论）" : "举报忽略");
        return "redirect:/admin/toReports";
    }

    /** v3.2.0 站点配置（仅站长） */
    @RequestMapping("/toSiteSettings")
    public String toSiteSettings(Model model) {
        model.addAttribute("configs", siteConfigService.findAll());
        return "admin/site-settings";
    }

    @PostMapping("/saveSiteConfig")
    public String saveSiteConfig(@RequestParam("configKey") String configKey,
                                 @RequestParam("configValue") String configValue,
                                 HttpServletRequest request) {
        siteConfigService.save(configKey, configValue, "");
        auditLogService.record(request.getSession(), ipOf(request), "site_config", "config", 0L,
                "修改站点配置 " + configKey);
        return "redirect:/admin/toSiteSettings";
    }

    /** v3.4.0 数据备份与恢复（仅站长） */
    @Autowired
    com.sw.blog.service.SWBlogBackupService backupService;

    @RequestMapping("/toBackup")
    public String toBackup(Model model) {
        model.addAttribute("tables", backupService.listTables());
        model.addAttribute("snapshots", backupService.listSnapshots());
        return "admin/backup";
    }

    /** 下载 SQL 备份文件 */
    @RequestMapping("/backup/export")
    public void exportBackup(javax.servlet.http.HttpServletResponse response,
                             HttpServletRequest request) throws java.io.IOException {
        String sql = backupService.exportSql();
        String filename = "sw-blog-backup-" + new java.text.SimpleDateFormat("yyyyMMdd-HHmmss").format(new java.util.Date()) + ".sql";
        response.setContentType("text/plain; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
        response.getWriter().write(sql);
        auditLogService.record(request.getSession(), ipOf(request), "backup_export", "backup", 0L,
                "导出 SQL 备份 " + filename);
    }

    /** 从上传的 SQL 脚本恢复 */
    @PostMapping("/restore")
    public String restore(@RequestParam("sqlFile") org.springframework.web.multipart.MultipartFile sqlFile,
                          HttpServletRequest request) {
        if (sqlFile == null || sqlFile.isEmpty()) {
            return "redirect:/admin/toBackup?error=empty";
        }
        if (sqlFile.getSize() > 10L * 1024 * 1024) {
            return "redirect:/admin/toBackup?error=tooLarge";
        }
        try {
            String sql = new String(sqlFile.getBytes(), java.nio.charset.StandardCharsets.UTF_8);
            int executed = backupService.restore(sql);
            auditLogService.record(request.getSession(), ipOf(request), "restore", "backup", 0L,
                    "执行 SQL 恢复脚本，共 " + executed + " 条语句（恢复前已自动快照）");
            return "redirect:/admin/toBackup?ok=" + executed;
        } catch (Exception e) {
            auditLogService.record(request.getSession(), ipOf(request), "restore_fail", "backup", 0L,
                    "SQL 恢复失败: " + e.getMessage());
            return "redirect:/admin/toBackup?error="
                    + java.net.URLEncoder.encode(String.valueOf(e.getMessage()), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    /** 手动创建快照（v3.6.0 P0） */
    @PostMapping("/snapshot/create")
    public String createSnapshot(HttpServletRequest request) {
        try {
            String name = backupService.createSnapshot("manual");
            auditLogService.record(request.getSession(), ipOf(request), "snapshot_create", "backup", 0L,
                    "创建数据库快照 " + name);
            return "redirect:/admin/toBackup?snapshot=" + name;
        } catch (Exception e) {
            return "redirect:/admin/toBackup?error="
                    + java.net.URLEncoder.encode(String.valueOf(e.getMessage()), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    /** 从快照回滚（v3.6.0 P0） */
    @PostMapping("/snapshot/rollback")
    public String rollbackSnapshot(@RequestParam("fileName") String fileName, HttpServletRequest request) {
        try {
            int executed = backupService.restoreSnapshot(fileName);
            auditLogService.record(request.getSession(), ipOf(request), "snapshot_rollback", "backup", 0L,
                    "回滚到快照 " + fileName + "，共 " + executed + " 条语句");
            return "redirect:/admin/toBackup?rolledBack=" + fileName;
        } catch (Exception e) {
            auditLogService.record(request.getSession(), ipOf(request), "snapshot_rollback_fail", "backup", 0L,
                    "回滚失败: " + e.getMessage());
            return "redirect:/admin/toBackup?error="
                    + java.net.URLEncoder.encode(String.valueOf(e.getMessage()), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    /** 删除快照（v3.6.0 P0） */
    @PostMapping("/snapshot/delete")
    public String deleteSnapshot(@RequestParam("fileName") String fileName, HttpServletRequest request) {
        try {
            boolean ok = backupService.deleteSnapshot(fileName);
            auditLogService.record(request.getSession(), ipOf(request), "snapshot_delete", "backup", 0L,
                    "删除快照 " + fileName);
            return "redirect:/admin/toBackup?deleted=" + ok;
        } catch (Exception e) {
            return "redirect:/admin/toBackup?error="
                    + java.net.URLEncoder.encode(String.valueOf(e.getMessage()), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    /** v3.5.0 自动审核控制台（仅站长） */
    @RequestMapping("/toModeration")
    public String toModeration(Model model) {
        Map<String, String> configs = new LinkedHashMap<>();
        List<SWBlogSiteConfig> all = siteConfigService.findAll();
        if (all != null) {
            for (SWBlogSiteConfig c : all) {
                if (c.getConfigKey() != null && c.getConfigKey().startsWith("auto_mod_")) {
                    configs.put(c.getConfigKey(), c.getConfigValue());
                }
            }
        }
        for (String key : MODERATION_KEYS) {
            if (!configs.containsKey(key)) {
                configs.put(key, siteConfigService.get(key, ""));
            }
        }
        model.addAttribute("modConfigs", configs);
        model.addAttribute("modStats", moderationService.stats());
        model.addAttribute("modLogs", moderationService.recentLogs(50));
        model.addAttribute("modPending", moderationService.pendingTargets(20));
        model.addAttribute("active", "moderation");
        return "admin/moderation";
    }

    /** 保存自动审核规则，仅接受白名单配置项 */
    @PostMapping("/saveModerationConfig")
    public String saveModerationConfig(@RequestParam Map<String, String> params,
                                       HttpServletRequest request) {
        int saved = 0;
        for (String key : MODERATION_KEYS) {
            String value = params.get(key);
            if (value != null) {
                siteConfigService.save(key, value.trim(), "");
                saved++;
            }
        }
        auditLogService.record(request.getSession(), ipOf(request), "auto_mod_config", "moderation", 0L,
                "修改自动审核配置 " + saved + " 项");
        return "redirect:/admin/toModeration?ok=" + saved;
    }

    /** 规则调整后批量重审当前待审内容 */
    @PostMapping("/recheckPending")
    public String recheckPending(HttpServletRequest request) {
        int pass = 0, reject = 0, stillPending = 0;
        for (SWBlogModerationTarget target : moderationService.pendingTargets(50)) {
            boolean post = "post".equals(target.getTargetType());
            Long id = target.getTargetId() == null ? 0L : target.getTargetId();
            SWBlogUser author = target.getAuthorId() == null
                    ? null : swBlogUserService.getUserById(target.getAuthorId());
            SWBlogModerationResult result = post
                    ? moderationService.reviewPost(author, target.getTitle(), target.getContent())
                    : moderationService.reviewComment(author, target.getContent());
            moderationService.record(target.getTargetType(), id, target.getAuthorId(), result);
            if (result.getDecision() == SWBlogModerationDecision.PASS) {
                if (post) {
                    swBlogPostService.changePostState(1, id);
                } else {
                    commentService.updateCommentStatus(id, (byte) 1);
                }
                pass++;
            } else if (result.getDecision() == SWBlogModerationDecision.REJECT) {
                if (post) {
                    swBlogPostService.changePostState(2, id);
                } else {
                    commentService.updateCommentStatus(id, (byte) 2);
                }
                reject++;
            } else {
                stillPending++;
            }
        }
        auditLogService.record(request.getSession(), ipOf(request), "auto_mod_recheck", "moderation", 0L,
                "批量重审待审内容：通过 " + pass + " / 拒绝 " + reject + " / 仍待审 " + stillPending);
        return "redirect:/admin/toModeration?rechecked=" + (pass + reject + stillPending);
    }

    private String ipOf(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip.length() > 60 ? ip.substring(0, 60) : ip;
    }
}
