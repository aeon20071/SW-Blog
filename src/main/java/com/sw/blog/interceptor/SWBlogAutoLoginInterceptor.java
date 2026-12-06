package com.sw.blog.interceptor;

import com.sw.blog.common.Constants;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogUserService;
import com.sw.blog.util.RememberMeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 自动登录拦截器（v1.8.0）
 *
 * <p>注册在登录校验拦截器之前、作用于所有页面：当 session 里没有用户但存在有效的
 * 「记住我」cookie 时，按 userId 查库、校验 HMAC 签名与有效期，然后写回 session。
 * 这样重开浏览器访问首页或任意页面都保持登录态，无需重复登录。</p>
 */
@Component
public class SWBlogAutoLoginInterceptor implements HandlerInterceptor {

    @Autowired
    private SWBlogUserService swBlogUserService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(Constants.USER_SESSION_KEY) != null) {
            return true;
        }
        String token = readCookie(request, Constants.REMEMBER_ME_COOKIE);
        if (!StringUtils.hasLength(token)) {
            return true;
        }
        Long userId = RememberMeUtil.peekUserId(token);
        SWBlogUser user = userId == null ? null : swBlogUserService.getUserById(userId);
        Long validId = user == null ? null
                : RememberMeUtil.validate(token, user.getPasswordMd5());
        if (validId != null && user.getUserStatus() != null && user.getUserStatus() == 0) {
            request.getSession(true).setAttribute(Constants.USER_SESSION_KEY, user);
        } else {
            // 令牌过期、伪造或改密后失效：清掉 cookie，避免每次请求都重试
            Cookie cookie = new Cookie(Constants.REMEMBER_ME_COOKIE, "");
            cookie.setPath("/");
            cookie.setMaxAge(0);
            cookie.setHttpOnly(true);
            response.addCookie(cookie);
        }
        return true;
    }

    private static String readCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
