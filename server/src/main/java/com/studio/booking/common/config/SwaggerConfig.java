package com.studio.booking.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger + Knife4j 配置
 * 
 * 访问地址：
 * - Swagger UI: http://localhost:8080/swagger-ui.html
 * - Knife4j:   http://localhost:8080/doc.html
 */
@Configuration
public class SwaggerConfig {

    /**
     * API基础信息配置
     */
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("摄影棚预约小程序 API")
                        .description("## 接口文档\n\n" +
                                "### 认证说明\n" +
                                "1. 调用登录接口获取Token\n" +
                                "2. 点击右上角【Authorize】按钮\n" +
                                "3. 输入 `Bearer {token}`\n\n" +
                                "### 开发团队\n" +
                                "- 零点摄影棚")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("零点摄影棚")
                                .email("support@studio.com")
                                .url("https://studio.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .schemaRequirement("Bearer", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("JWT认证令牌"))
                .addSecurityItem(new SecurityRequirement().addList("Bearer"));
    }
}
