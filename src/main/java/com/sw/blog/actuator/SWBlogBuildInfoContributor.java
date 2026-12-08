/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.actuator;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/** v3.8.0 工程化：/actuator/info 输出应用版本与当前数据库迁移版本。 */
@Component
public class SWBlogBuildInfoContributor implements InfoContributor {

    @Autowired(required = false)
    private Flyway flyway;

    @Value("${info.app.version:v3.8.0}")
    private String version;

    @Value("${blog.timezone:Asia/Shanghai}")
    private String timezone;

    @Override
    public void contribute(Info.Builder builder) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("name", "SW-Blog");
        info.put("version", version);
        info.put("timezone", timezone);
        if (flyway != null && flyway.info() != null && flyway.info().current() != null
                && flyway.info().current().getVersion() != null) {
            info.put("databaseMigration", flyway.info().current().getVersion().getVersion());
        }
        builder.withDetail("swBlog", info);
    }
}
