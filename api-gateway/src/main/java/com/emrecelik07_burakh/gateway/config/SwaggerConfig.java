package com.emrecelik07_burakh.gateway.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

        private static final String SECURITY_SCHEME_NAME = "Bearer Authentication";

        @Bean
        public OpenAPI apiInfo() {
                return new OpenAPI()
                                .info(new Info()
                                                .title("Core Banking API Gateway")
                                                .description("API Gateway for Core Banking Demo Application")
                                                .version("1.0.0"))
                                .components(new Components()
                                                .addSecuritySchemes(SECURITY_SCHEME_NAME, createSecurityScheme()))
                                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME));
        }

        private SecurityScheme createSecurityScheme() {
                return new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter your JWT access token obtained from /api/auth/login");
        }
}
