package com.streamlineideas.springbootauth.config;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("JWT Auth Service")
                        .version("1.0")
                        .description("Demo API for JWT-based authentication with access+refresh tokens and role-based authorization"));
    }
}
