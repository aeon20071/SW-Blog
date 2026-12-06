package com.sw.blog.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * 登录记忆令牌（v1.8.0）
 *
 * <p>令牌格式：userId:expiresAtMillis:hmac。签名密钥由服务端常量 + 用户密码 MD5 组成，
 * 因此用户改密后旧令牌会立即失效；令牌带有效期，浏览器 cookie 也设置同样的 MaxAge。
 * 仅用于本地毕设/社团站点，避免用户反复输入账号密码，不存放明文密码。</p>
 */
public final class RememberMeUtil {

    /** 30 天 */
    public static final int COOKIE_MAX_AGE = 30 * 24 * 60 * 60;

    private static final String SECRET = "SW-Blog-2026-M3-RememberMe-Secret";

    private RememberMeUtil() {
    }

    public static String create(Long userId, String passwordMd5) {
        long expires = System.currentTimeMillis() + (long) COOKIE_MAX_AGE * 1000L;
        String payload = userId + ":" + expires;
        return payload + ":" + hmac(payload, passwordMd5);
    }

    /**
     * 校验令牌，成功返回 userId，失败返回 null。
     */
    public static Long validate(String token, String passwordMd5) {
        if (token == null || passwordMd5 == null) {
            return null;
        }
        String[] parts = token.split(":");
        if (parts.length != 3) {
            return null;
        }
        try {
            long expires = Long.parseLong(parts[1]);
            if (expires < System.currentTimeMillis()) {
                return null;
            }
            String expected = hmac(parts[0] + ":" + parts[1], passwordMd5);
            if (!MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }
            return Long.parseLong(parts[0]);
        } catch (Exception e) {
            return null;
        }
    }

    /** 从令牌中读取 userId（仅用于查库，真正有效性由 validate 判定） */
    public static Long peekUserId(String token) {
        if (token == null) {
            return null;
        }
        try {
            return Long.parseLong(token.split(":")[0]);
        } catch (Exception e) {
            return null;
        }
    }

    private static String hmac(String data, String passwordMd5) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            byte[] key = (SECRET + "|" + passwordMd5).getBytes(StandardCharsets.UTF_8);
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("无法生成登录记忆令牌", e);
        }
    }
}
