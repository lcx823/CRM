package com.crm.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI crmOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("CRM 客户管理系统 API")
                .description("客户、营销、服务、报表与系统设置模块的 RESTful 接口文档")
                .version("1.0.0")
                .contact(new Contact().name("CRM 项目组")));
    }
}
