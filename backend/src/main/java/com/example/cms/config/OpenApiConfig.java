package com.example.cms.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cmsOpenApi() {
        return new OpenAPI().info(new Info()
                .title("企业官网 CMS API")
                .version("v1")
                .description("公开接口 /api/v1/public/*，管理接口 /api/v1/admin/*（需认证）"));
    }
}
