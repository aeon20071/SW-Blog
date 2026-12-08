/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.controller.common;

import com.sw.blog.common.Constants;
import com.sw.blog.entity.SWBlogUser;
import com.sw.blog.service.SWBlogMediaService;
import com.sw.blog.util.Result;
import com.sw.blog.util.ResultGenerator;
import com.sw.blog.util.SystemUtil;
import com.sw.blog.util.UploadGuard;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;
import org.springframework.beans.factory.annotation.Autowired;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


@Controller
public class UploadController {

    @Autowired
    private SWBlogMediaService mediaService;

    @PostMapping({"/uploadFile"})
    @ResponseBody
    public Result upload(HttpServletRequest httpServletRequest, @RequestParam("file") MultipartFile file)
            throws URISyntaxException {
        try {
            String newFileName = saveOne(file);
            String url = publicUrl(httpServletRequest, newFileName);
            registerMedia(newFileName, file, url, httpServletRequest);
            Result result = ResultGenerator.genSuccessResult();
            result.setData(url);
            return result;
        } catch (UploadGuard.UploadRejectedException e) {
            return ResultGenerator.genFailResult(e.getMessage());
        } catch (IOException e) {
            return ResultGenerator.genFailResult("文件上传失败");
        }
    }

    @PostMapping({"/uploadFiles"})
    @ResponseBody
    public Result uploadV2(HttpServletRequest httpServletRequest) throws URISyntaxException {
        List<MultipartFile> multipartFiles = new ArrayList<>(8);
        CommonsMultipartResolver multipartResolver =
                new CommonsMultipartResolver(httpServletRequest.getSession().getServletContext());
        if (multipartResolver.isMultipart(httpServletRequest)) {
            MultipartHttpServletRequest multiRequest = (MultipartHttpServletRequest) httpServletRequest;
            Iterator<String> iter = multiRequest.getFileNames();
            while (iter.hasNext()) {
                if (multipartFiles.size() >= 5) {
                    return ResultGenerator.genFailResult("最多上传5张图片");
                }
                MultipartFile file = multiRequest.getFile(iter.next());
                if (file != null) {
                    multipartFiles.add(file);
                }
            }
        }
        if (CollectionUtils.isEmpty(multipartFiles)) {
            return ResultGenerator.genFailResult("参数异常");
        }

        List<String> fileNames = new ArrayList<>(multipartFiles.size());
        try {
            for (MultipartFile file : multipartFiles) {
                fileNames.add(saveOne(file));
            }
        } catch (UploadGuard.UploadRejectedException e) {
            // 批量上传部分失败时清理已落盘文件，避免留下孤立文件
            rollbackFiles(fileNames);
            return ResultGenerator.genFailResult(e.getMessage());
        } catch (IOException e) {
            rollbackFiles(fileNames);
            return ResultGenerator.genFailResult("文件上传失败");
        }
        List<String> urls = new ArrayList<>(fileNames.size());
        for (int i = 0; i < fileNames.size(); i++) {
            String name = fileNames.get(i);
            String url = publicUrl(httpServletRequest, name);
            urls.add(url);
            registerMedia(name, multipartFiles.get(i), url, httpServletRequest);
        }
        Result resultSuccess = ResultGenerator.genSuccessResult();
        resultSuccess.setData(urls);
        return resultSuccess;
    }

    /** 校验、生成安全文件名并落盘，返回磁盘文件名（非 URL） */
    private String saveOne(MultipartFile file) throws IOException {
        String ext = UploadGuard.validate(file);
        String newFileName = UploadGuard.newFileName(ext);
        File directory = new File(Constants.FILE_UPLOAD_DIC);
        if (!directory.exists() && !directory.mkdirs() && !directory.exists()) {
            throw new IOException("文件夹创建失败,路径为：" + directory);
        }
        file.transferTo(new File(Constants.FILE_UPLOAD_DIC + newFileName));
        return newFileName;
    }

    /** v3.7.0 P1：上传成功后登记到媒体库，便于列表、复用、删除与容量统计 */
    private void registerMedia(String fileName, MultipartFile file, String url, HttpServletRequest request) {
        Long uploaderId = 0L;
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(Constants.USER_SESSION_KEY) instanceof SWBlogUser) {
            uploaderId = ((SWBlogUser) session.getAttribute(Constants.USER_SESSION_KEY)).getUserId();
        }
        mediaService.register(fileName, file.getOriginalFilename(), url, file.getContentType(), file.getSize(), uploaderId);
    }

    private void rollbackFiles(List<String> fileNames) {
        for (String name : fileNames) {
            File f = new File(Constants.FILE_UPLOAD_DIC + name);
            if (f.exists()) {
                // noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }

    private String publicUrl(HttpServletRequest request, String fileName) throws URISyntaxException {
        return SystemUtil.getHost(new URI(request.getRequestURL() + "")) + "/upload/" + fileName;
    }
}
