/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.entity;

/** v3.6.0 P0 恢复前自动快照的元信息 */
public class SWBlogSnapshot {
    private String fileName;
    private long createTime;
    private long size;
    private String reason;

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public long getCreateTime() { return createTime; }
    public void setCreateTime(long createTime) { this.createTime = createTime; }
    public long getSize() { return size; }
    public void setSize(long size) { this.size = size; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
