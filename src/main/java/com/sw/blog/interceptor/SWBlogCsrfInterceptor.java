/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.interceptor;

import com.sw.blog.common.Constants;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 后台 CSRF 防护（v3.1.0）：
 * GET 页面访问时签发会话令牌，后台所有 POST 写操作必须带 _csrf 参数或 X-CSRF-Token 请求头。
 * 令牌与会话绑定，外部站点无法凭空构造，配合 SameSite=Lax cookie 双重拦截跨站写入。
 */
@Component
public class SWBlogCsrfInterceptor implements HandlerInterceptor {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(true);
        String token = (String) session.getAttribute(Constants.CSRF_TOKEN_KEY);
        if (token == null) {
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(Constants.CSRF_TOKEN_KEY, token);
        }
        if (!isWrite(request.getMethod())) {
            return true;
        }
        String provided = request.getParameter(Constants.CSRF_PARAM);
        if (provided == null || provided.isEmpty()) {
            provided = request.getHeader("X-CSRF-Token");
        }
        if (provided != null && MessageDigest.isEqual(
                token.getBytes(StandardCharsets.UTF_8), provided.getBytes(StandardCharsets.UTF_8))) {
            return true;
        }
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF 校验失败");
        return false;
    }

    private boolean isWrite(String method) {
        return !"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method)
                && !"OPTIONS".equalsIgnoreCase(method) && !"TRACE".equalsIgnoreCase(method);
    }
}
