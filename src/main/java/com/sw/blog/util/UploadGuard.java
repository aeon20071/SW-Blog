/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * v3.6.0 P0 上传安全：扩展名白名单 + MIME 校验 + 文件头魔数校验 + 大小限制 + 文件名净化。
 * 纯工具类，便于单元测试；不依赖 Servlet 容器。
 */
public final class UploadGuard {

    /** 单文件上限 5MB */
    public static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    /** 只允许常见位图；SVG 可执行脚本，明确排除 */
    private static final Set<String> ALLOWED_EXT = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("jpg", "jpeg", "png", "gif", "webp", "bmp")));

    private static final Set<String> ALLOWED_MIME = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("image/jpeg", "image/png", "image/gif", "image/webp", "image/bmp")));

    private UploadGuard() {
    }

    /** 上传被拒绝时抛出，message 可直接回显给用户 */
    public static class UploadRejectedException extends RuntimeException {
        public UploadRejectedException(String message) {
            super(message);
        }
    }

    /**
     * 从原始文件名提取净化后的小写扩展名。
     * 兼容 null、无扩展名、Windows 路径、隐藏文件、路径穿越等输入。
     */
    public static String safeExtension(String originalName) {
        if (originalName == null || originalName.trim().isEmpty()) {
            throw new UploadRejectedException("文件名不能为空");
        }
        // 取最后一段路径，阻断 C:\fakepath\..\evil.jsp 之类的输入
        String name = originalName.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        name = name.trim();
        int dot = name.lastIndexOf('.');
        if (dot <= 0 || dot == name.length() - 1) {
            throw new UploadRejectedException("文件缺少有效的扩展名");
        }
        String ext = name.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!ext.matches("[a-z0-9]{1,8}")) {
            throw new UploadRejectedException("文件扩展名不合法");
        }
        if (!ALLOWED_EXT.contains(ext)) {
            throw new UploadRejectedException("仅支持 JPG / PNG / GIF / WEBP / BMP 图片");
        }
        return ext;
    }

    /** 校验 MIME（允许 application/octet-stream，浏览器/客户端常传通用类型） */
    public static void validateContentType(String contentType) {
        if (contentType == null || contentType.trim().isEmpty()) {
            return;
        }
        String mime = contentType.toLowerCase(Locale.ROOT).split(";")[0].trim();
        if (!ALLOWED_MIME.contains(mime) && !"application/octet-stream".equals(mime)) {
            throw new UploadRejectedException("文件类型不允许");
        }
    }

    /** 校验文件头魔数，防止把 jsp/html 改成 .png 上传 */
    public static void validateMagic(byte[] head, String ext) {
        if (head == null || head.length < 3) {
            throw new UploadRejectedException("文件内容无效");
        }
        boolean ok;
        switch (ext) {
            case "jpg":
            case "jpeg":
                ok = head.length >= 3 && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8
                        && (head[2] & 0xFF) == 0xFF;
                break;
            case "png":
                ok = startsWith(head, new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A});
                break;
            case "gif":
                ok = startsWith(head, new byte[]{'G', 'I', 'F', '8'});
                break;
            case "bmp":
                ok = startsWith(head, new byte[]{'B', 'M'});
                break;
            case "webp":
                ok = head.length >= 12 && startsWith(head, new byte[]{'R', 'I', 'F', 'F'})
                        && head[8] == 'W' && head[9] == 'E' && head[10] == 'B' && head[11] == 'P';
                break;
            default:
                ok = false;
        }
        if (!ok) {
            throw new UploadRejectedException("文件内容与图片格式不符");
        }
    }

    private static boolean startsWith(byte[] actual, byte[] expected) {
        if (actual.length < expected.length) {
            return false;
        }
        for (int i = 0; i < expected.length; i++) {
            if (actual[i] != expected[i]) {
                return false;
            }
        }
        return true;
    }

    /** 完整校验一个上传文件，返回白名单扩展名 */
    public static String validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new UploadRejectedException("文件不能为空");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new UploadRejectedException("文件大小不能超过 5MB");
        }
        String ext = safeExtension(file.getOriginalFilename());
        validateContentType(file.getContentType());
        byte[] head = new byte[12];
        int read;
        try (InputStream in = file.getInputStream()) {
            read = in.read(head);
        } catch (IOException e) {
            throw new UploadRejectedException("读取文件失败");
        }
        if (read <= 0) {
            throw new UploadRejectedException("文件内容为空");
        }
        validateMagic(Arrays.copyOf(head, read), ext);
        return ext;
    }

    /** 生成不含用户输入的随机文件名，杜绝路径穿越与特殊字符 */
    public static String newFileName(String ext) {
        String safeExt = safeExtension("image." + ext);
        return new java.text.SimpleDateFormat("yyyyMMdd_HHmmss").format(new java.util.Date())
                + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12)
                + "." + safeExt;
    }
}
