/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.common;



public class Constants {
    //public final static String FILE_UPLOAD_DIC = "/opt/image/upload/";//上传文件的默认url前缀，根据部署设置自行修改
    public final static String FILE_UPLOAD_DIC = "D:\\upload\\";//上传文件的默认url前缀，根据部署设置自行修改

    /** v3.6.0 P0：数据库恢复前自动快照目录（相对应用工作目录） */
    public final static String BACKUP_DIC = "backups";

    public final static String USER_SESSION_KEY = "swBlogUser";//session中user的key

    public final static String VERIFY_CODE_KEY = "userVerifyCode";//验证码key

    /** 登录记忆 cookie 名（v1.8.0） */
    public final static String REMEMBER_ME_COOKIE = "swBlogRemember";

    /** CSRF 会话令牌（v3.1.0） */
    public final static String CSRF_TOKEN_KEY = "swBlogCsrfToken";

    /** CSRF 表单字段名 / 请求头名 */
    public final static String CSRF_PARAM = "_csrf";
}
