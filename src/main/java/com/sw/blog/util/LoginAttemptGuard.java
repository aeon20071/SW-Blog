/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.util;

import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 登录失败限流（v3.1.0）：同一账号 + IP 10 分钟内失败 5 次即锁定 15 分钟。
 * 验证码可刷新绕过，因此失败计数放在验证码校验之前/之后统一记录，不依赖验证码本身。
 */
@Component
public class LoginAttemptGuard {

    private static final int MAX_FAILURES = 5;
    private static final long WINDOW_MS = TimeUnit.MINUTES.toMillis(10);
    private static final long LOCK_MS = TimeUnit.MINUTES.toMillis(15);

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    /** 是否处于锁定状态。 */
    public boolean isLocked(String key) {
        Attempt attempt = attempts.get(key);
        return attempt != null && attempt.lockedUntil > System.currentTimeMillis();
    }

    /** 剩余锁定秒数，未锁定时为 0。 */
    public long remainingSeconds(String key) {
        Attempt attempt = attempts.get(key);
        if (attempt == null || attempt.lockedUntil <= System.currentTimeMillis()) {
            return 0;
        }
        return (attempt.lockedUntil - System.currentTimeMillis()) / 1000 + 1;
    }

    /** 记录一次失败；达到阈值后开始锁定。 */
    public void recordFailure(String key) {
        if (key == null) {
            return;
        }
        long now = System.currentTimeMillis();
        Attempt attempt = attempts.computeIfAbsent(key, k -> new Attempt());
        if (attempt.lockedUntil > now) {
            return;
        }
        if (now - attempt.firstFailure > WINDOW_MS) {
            attempt.failures = 0;
            attempt.firstFailure = now;
        }
        attempt.failures++;
        if (attempt.failures >= MAX_FAILURES) {
            attempt.lockedUntil = now + LOCK_MS;
        }
        prune(now);
    }

    /** 登录成功后清除该键的失败记录。 */
    public void clear(String key) {
        attempts.remove(key);
    }

    private void prune(long now) {
        if (attempts.size() < 4096) {
            return;
        }
        Iterator<Map.Entry<String, Attempt>> it = attempts.entrySet().iterator();
        while (it.hasNext()) {
            Attempt a = it.next().getValue();
            if (a.lockedUntil <= now && now - a.firstFailure > WINDOW_MS) {
                it.remove();
            }
        }
    }

    private static class Attempt {
        private int failures;
        private long firstFailure = System.currentTimeMillis();
        private long lockedUntil;
    }
}
