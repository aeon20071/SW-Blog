/**
 * SW-Blog · 软件协会官方博客
 * Copyright (c) 2026 aeon20071 all rights reserved.
 * Author: aeon20071  |  https://github.com/aeon20071/SW-Blog
 * 版权所有，侵权必究！
 */
package com.sw.blog.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** v3.8.0 工程化：OpenAPI 3 文档元数据。会话 Cookie + CSRF 令牌在接口说明中标注。 */
@Configuration
public class SWBlogOpenApiConfig {

    @Bean
    public OpenAPI swBlogOpenApi(@Value("${info.app.version:v3.8.0}") String version) {
        String sessionAuth = "swBlogSession";
        return new OpenAPI()
                .info(new Info()
                        .title("SW-Blog API")
                        .version(version)
                        .description("软件协会官方博客接口文档。写操作需登录会话并回传 CSRF 令牌。")
                        .license(new License().name("GPL-3.0").url("https://www.gnu.org/licenses/gpl-3.0.html")))
                .components(new Components().addSecuritySchemes(sessionAuth,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name("JSESSIONID")
                                .description("登录后获取的会话 Cookie；后台写操作还需表单字段 _csrf")))
                .addSecurityItem(new SecurityRequirement().addList(sessionAuth));
    }
}
