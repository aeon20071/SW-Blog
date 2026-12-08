package com.sw.blog.controller.rest;

import com.sw.blog.common.Constants;
import com.sw.blog.common.ServiceResultEnum;
import com.sw.blog.entity.SWBlogPost;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.entity.RecentCommentListEntity;
import com.sw.blog.service.SWBlogPostCollectService;
import com.sw.blog.service.SWBlogPostCommentService;
import com.sw.blog.service.SWBlogPostService;
import com.sw.blog.service.SWBlogUserService;
import com.sw.blog.util.LoginAttemptGuard;
import com.sw.blog.util.PatternUtil;
import com.sw.blog.util.Result;
import com.sw.blog.util.ResultGenerator;
import com.sw.blog.util.RememberMeUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
public class SWBlogUserController {

    @Resource
    private SWBlogUserService swBlogUserService;

    @Resource
    private SWBlogPostService swBlogPostService;

    @Resource
    private SWBlogPostCollectService swBlogPostCollectService;

    @Resource
    private SWBlogPostCommentService swBlogPostCommentService;

    @Resource
    private LoginAttemptGuard loginAttemptGuard;

    @Resource
    private com.sw.blog.service.SWBlogFollowService followService;

    @Resource
    private com.sw.blog.service.SWBlogPointsService pointsService;

    @GetMapping({"/login", "/login.html"})
    public String loginPage(HttpServletRequest request,
                            @RequestParam(value = "redirect", required = false) String redirect,
                            Model model) {
        // v1.8.0：已经登录（含「记住我」自动恢复）就不必再看到登录表单
        if (request.getSession(false) != null
                && request.getSession(false).getAttribute(Constants.USER_SESSION_KEY) != null) {
            // v2.9.0：带后台回跳参数时优先回后台（权限由后台拦截器判定）
            if (redirect != null && redirect.startsWith("/admin")) {
                return "redirect:" + redirect;
            }
            return "redirect:/index";
        }
        // 仅允许站内后台路径回跳，防止开放重定向
        if (redirect != null && redirect.startsWith("/admin")) {
            model.addAttribute("loginRedirect", redirect);
        }
        return "user/login";
    }

    @GetMapping({"/register", "/register.html"})
    public String registerPage() {
        return "user/reg";
    }

    @GetMapping("/userCenter/{userId}")
    public String userCenterPage(HttpServletRequest request, @PathVariable("userId") Long userId) {
        //基本用户信息
        SWBlogUser swBlogUser = swBlogUserService.getUserById(userId);
        if (swBlogUser == null) {
            return "error/error_404";
        }

        //近期发布的帖子
        List<SWBlogPost> recentPostList = swBlogPostService.getRecentPostListByUserId(userId);

        //近期回复的内容
        List<RecentCommentListEntity> recentCommentList = swBlogPostCommentService.getRecentCommentListByUserId(userId);

        // v3.4.0 社区能力：关注关系 / 积分等级 / 勋章
        SWBlogUser viewer = (SWBlogUser) request.getSession().getAttribute(Constants.USER_SESSION_KEY);
        request.setAttribute("followingCount", followService.countFollowing(userId));
        request.setAttribute("followerCount", followService.countFollowers(userId));
        request.setAttribute("isFollowing", viewer != null && followService.isFollowing(viewer.getUserId(), userId));
        request.setAttribute("isSelf", viewer != null && userId.equals(viewer.getUserId()));
        request.setAttribute("viewerPoints", viewer == null ? 0 : (viewer.getUserPoints() == null ? 0 : viewer.getUserPoints()));
        request.setAttribute("userBadges", pointsService.listBadges(userId));
        // v3.4.0 每日积分与勋章结算（页面访问时补齐，不影响正常浏览）
        pointsService.checkAndGrantBadges(userId);

        // v3.7.0 P1：用户主页文章 / 评论 / 收藏分栏
        List<SWBlogPost> collectedPostList = swBlogPostCollectService.getCollectRecordsByUserId(userId);
        request.setAttribute("collectedPostList", collectedPostList);
        request.setAttribute("swBlogUser", swBlogUser);
        request.setAttribute("recentPostList", recentPostList);
        request.setAttribute("recentCommentList", recentCommentList);
        return "user/home";
    }

    @GetMapping("/userSet")
    public String userSetPage(HttpServletRequest request) {
        SWBlogUser currentUser = (SWBlogUser) request.getSession().getAttribute(Constants.USER_SESSION_KEY);
        request.setAttribute("swBlogUser", currentUser);
        return "user/set";
    }

    @GetMapping("/myCenter")
    public String myCenterPage(HttpServletRequest request) {

        //基本用户信息
        SWBlogUser currentUser = (SWBlogUser) request.getSession().getAttribute(Constants.USER_SESSION_KEY);

        //我发的贴
        List<SWBlogPost> swBlogPostList = swBlogPostService.getSWBlogPostList(currentUser.getUserId());
        int swBlogPostCount = 0;
        if (!CollectionUtils.isEmpty(swBlogPostList)) {
            swBlogPostCount = swBlogPostList.size();
        }

        //我收藏的贴
        List<SWBlogPost> collectRecords = swBlogPostCollectService.getCollectRecordsByUserId(currentUser.getUserId());
        int myCollectSWBlogPostCount = 0;
        if (!CollectionUtils.isEmpty(collectRecords)) {
            myCollectSWBlogPostCount = collectRecords.size();
        }

        request.setAttribute("swBlogPostList", swBlogPostList);
        request.setAttribute("swBlogPostCount", swBlogPostCount);
        request.setAttribute("collectRecords", collectRecords);
        request.setAttribute("myCollectSWBlogPostCount", myCollectSWBlogPostCount);
        request.setAttribute("swBlogUser", currentUser);
        return "user/index";
    }

    @PostMapping("/updateUserInfo")
    @ResponseBody
    public Result updateInfo(@RequestParam("nickName") String nickName,
                             @RequestParam("userGender") int userGender,
                             @RequestParam("location") String location,
                             @RequestParam("introduce") String introduce,
                             HttpSession httpSession) {

        if (!StringUtils.hasLength(nickName)) {
            return ResultGenerator.genFailResult("nickName参数错误");
        }
        if (userGender < 1 || userGender > 2) {
            return ResultGenerator.genFailResult("userGender参数错误");
        }
        if (!StringUtils.hasLength(location)) {
            return ResultGenerator.genFailResult("location参数错误");
        }
        if (!StringUtils.hasLength(introduce)) {
            return ResultGenerator.genFailResult("introduce参数错误");
        }
        SWBlogUser swBlogUser = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        swBlogUser.setNickName(nickName);
        if (userGender == 1) {
            swBlogUser.setGender("男");
        }
        if (userGender == 2) {
            swBlogUser.setGender("女");
        }
        swBlogUser.setLocation(location);
        swBlogUser.setIntroduce(introduce);
        if (swBlogUserService.updateUserInfo(swBlogUser, httpSession)) {
            Result result = ResultGenerator.genSuccessResult();
            return result;
        } else {
            Result result = ResultGenerator.genFailResult("修改失败");
            return result;
        }
    }

    /** v3.4.0 邮件通知开关：只有站长开启站点邮件兜底后才会真正发信。 */
    @PostMapping("/updateEmailNotify")
    @ResponseBody
    public Result updateEmailNotify(@RequestParam("emailNotify") int emailNotify, HttpSession httpSession) {
        SWBlogUser user = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        if (user == null) {
            return ResultGenerator.genFailResult("请先登录");
        }
        SWBlogUser fresh = swBlogUserService.getUserById(user.getUserId());
        if (fresh == null) {
            return ResultGenerator.genFailResult("用户不存在");
        }
        fresh.setEmailNotify((byte) (emailNotify == 1 ? 1 : 0));
        if (swBlogUserService.updateEmailNotify(fresh, httpSession)) {
            return ResultGenerator.genSuccessResult();
        }
        return ResultGenerator.genFailResult("修改失败");
    }

    @PostMapping("/updateHeadImg")
    @ResponseBody
    public Result updateHeadImg(@RequestParam("userHeadImg") String userHeadImg,
                                HttpSession httpSession) {

        if (!StringUtils.hasLength(userHeadImg)) {
            return ResultGenerator.genFailResult("userHeadImg参数错误");
        }
        SWBlogUser swBlogUser = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
        swBlogUser.setHeadImgUrl(userHeadImg);
        if (swBlogUserService.updateUserHeadImg(swBlogUser, httpSession)) {
            Result result = ResultGenerator.genSuccessResult();
            return result;
        } else {
            Result result = ResultGenerator.genFailResult("修改失败");
            return result;
        }
    }

    @PostMapping("/updatePassword")
    @ResponseBody
    public Result passwordUpdate(HttpServletRequest request, HttpServletResponse response,
                                 @RequestParam("originalPassword") String originalPassword,
                                 @RequestParam("newPassword") String newPassword) {
        if (!StringUtils.hasLength(originalPassword) || !StringUtils.hasLength(newPassword)) {
            return ResultGenerator.genFailResult("参数不能为空");
        }
        SWBlogUser currentUser = (SWBlogUser) request.getSession().getAttribute(Constants.USER_SESSION_KEY);
        if (swBlogUserService.updatePassword(currentUser.getUserId(), originalPassword, newPassword)) {
            //修改成功后清空session中的数据，前端控制跳转至登录页
            request.getSession().removeAttribute(Constants.USER_SESSION_KEY);
            // 改密后旧的自动登录令牌必须失效
            clearRememberCookie(response);
            return ResultGenerator.genSuccessResult();
        } else {
            return ResultGenerator.genFailResult("修改失败");
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession httpSession, HttpServletResponse response) {
        httpSession.removeAttribute(Constants.USER_SESSION_KEY);
        // 「记住我」必须随主动退出一起失效，否则下次访问又会自动登录回来
        clearRememberCookie(response);
        return "redirect:/login";
    }

    @PostMapping("/register")
    @ResponseBody
    public Result register(@RequestParam("loginName") String loginName,
                           @RequestParam("verifyCode") String verifyCode,
                           @RequestParam("nickName") String nickName,
                           @RequestParam("password") String password,
                           HttpSession httpSession) {
        if (!StringUtils.hasLength(loginName)) {
            return ResultGenerator.genFailResult(ServiceResultEnum.LOGIN_NAME_NULL.getResult());
        }
        if (!PatternUtil.isEmail(loginName)) {
            return ResultGenerator.genFailResult(ServiceResultEnum.LOGIN_NAME_NOT_EMAIL.getResult());
        }
        if (!StringUtils.hasLength(password)) {
            return ResultGenerator.genFailResult(ServiceResultEnum.LOGIN_PASSWORD_NULL.getResult());
        }
        if (!StringUtils.hasLength(verifyCode)) {
            return ResultGenerator.genFailResult(ServiceResultEnum.LOGIN_VERIFY_CODE_NULL.getResult());
        }
        Object savedCode = httpSession.getAttribute(Constants.VERIFY_CODE_KEY);
        if (!(savedCode instanceof String) || !verifyCode.trim().equalsIgnoreCase((String) savedCode)) {
            return ResultGenerator.genFailResult(ServiceResultEnum.LOGIN_VERIFY_CODE_ERROR.getResult());
        }
        String registerResult = swBlogUserService.register(loginName, password, nickName);
        //注册成功
        if (ServiceResultEnum.SUCCESS.getResult().equals(registerResult)) {
            httpSession.removeAttribute(Constants.VERIFY_CODE_KEY);//删除session中的验证码
            return ResultGenerator.genSuccessResult();
        }
        //注册失败
        return ResultGenerator.genFailResult(registerResult);
    }


    @PostMapping("/login")
    @ResponseBody
    public Result login(@RequestParam("loginName") String loginName,
                        @RequestParam("verifyCode") String verifyCode,
                        @RequestParam("password") String password,
                        @RequestParam(value = "rememberMe", required = false) String rememberMe,
                        HttpServletRequest request,
                        HttpSession httpSession,
                        HttpServletResponse response) {
        String guardKey = (loginName == null ? "" : loginName.trim().toLowerCase())
                + "|" + ipOf(request);
        if (loginAttemptGuard.isLocked(guardKey)) {
            return ResultGenerator.genFailResult("登录失败次数过多，请 " + loginAttemptGuard.remainingSeconds(guardKey) + " 秒后重试");
        }
        String invalid = validateLoginParams(loginName, verifyCode, password, httpSession);
        if (invalid != null) {
            loginAttemptGuard.recordFailure(guardKey);
            return ResultGenerator.genFailResult(invalid);
        }
        String loginResult = swBlogUserService.login(loginName, password, httpSession);
        if (ServiceResultEnum.SUCCESS.getResult().equals(loginResult)) {
            loginAttemptGuard.clear(guardKey);
            httpSession.removeAttribute(Constants.VERIFY_CODE_KEY);//删除session中的验证码
            // v1.8.0 登录记忆：勾选后签发 30 天有效、绑定密码摘要的签名令牌
            if ("1".equals(rememberMe) || "on".equalsIgnoreCase(rememberMe)
                    || "true".equalsIgnoreCase(rememberMe)) {
                SWBlogUser user = (SWBlogUser) httpSession.getAttribute(Constants.USER_SESSION_KEY);
                if (user != null) {
                    writeRememberCookie(response, user);
                }
            } else {
                clearRememberCookie(response);
            }
            return ResultGenerator.genSuccessResult();
        }
        loginAttemptGuard.recordFailure(guardKey);
        return ResultGenerator.genFailResult(loginResult);
    }

    private String validateLoginParams(String loginName, String verifyCode, String password, HttpSession httpSession) {
        if (!StringUtils.hasLength(loginName)) {
            return ServiceResultEnum.LOGIN_NAME_NULL.getResult();
        }
        if (!PatternUtil.isEmail(loginName)) {
            return ServiceResultEnum.LOGIN_NAME_NOT_EMAIL.getResult();
        }
        if (!StringUtils.hasLength(password)) {
            return ServiceResultEnum.LOGIN_PASSWORD_NULL.getResult();
        }
        if (!StringUtils.hasLength(verifyCode)) {
            return ServiceResultEnum.LOGIN_VERIFY_CODE_NULL.getResult();
        }
        Object savedCode = httpSession.getAttribute(Constants.VERIFY_CODE_KEY);
        if (!(savedCode instanceof String) || !verifyCode.trim().equalsIgnoreCase((String) savedCode)) {
            return ServiceResultEnum.LOGIN_VERIFY_CODE_ERROR.getResult();
        }
        return null;
    }

    private String ipOf(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip.length() > 60 ? ip.substring(0, 60) : ip;
    }

    private void writeRememberCookie(HttpServletResponse response, SWBlogUser user) {
        // Servlet 4 的 Cookie 不支持 setAttribute，直接写 Set-Cookie 以带上 SameSite
        String value = RememberMeUtil.create(user.getUserId(), user.getPasswordMd5());
        response.addHeader("Set-Cookie", Constants.REMEMBER_ME_COOKIE + "=" + value
                + "; Path=/; Max-Age=" + RememberMeUtil.COOKIE_MAX_AGE + "; HttpOnly; SameSite=Lax");
    }

    private void clearRememberCookie(HttpServletResponse response) {
        response.addHeader("Set-Cookie", Constants.REMEMBER_ME_COOKIE + "="
                + "; Path=/; Max-Age=0; HttpOnly; SameSite=Lax");
    }
}
