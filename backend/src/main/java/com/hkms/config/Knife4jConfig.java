package com.hkms.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j / OpenAPI 文档配置，访问 http://localhost:8080/api/v1/doc.html
 */
@Configuration
public class Knife4jConfig {

    private static final String SECURITY_SCHEME = "BearerAuth";

    @Bean
    public OpenAPI housekeepingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("便民钟点工服务匹配管理系统 接口文档")
                        .description("三端（居民 / 钟点工 / 管理员）接口，统一返回 Result<T>，HTTP 状态恒为 200")
                        .version("1.0.0")
                        .contact(new Contact().name("莫德江")))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME));
    }

    @Bean
    public GroupedOpenApi residentApi() {
        return GroupedOpenApi.builder().group("01-居民端").pathsToMatch("/resident/**").build();
    }

    @Bean
    public GroupedOpenApi workerApi() {
        return GroupedOpenApi.builder().group("02-钟点工端").pathsToMatch("/worker/**").build();
    }

    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder().group("03-管理端").pathsToMatch("/admin/**").build();
    }

    @Bean
    public GroupedOpenApi commonApi() {
        return GroupedOpenApi.builder().group("04-公共").pathsToMatch("/auth/**", "/common/**", "/file/**").build();
    }
}
