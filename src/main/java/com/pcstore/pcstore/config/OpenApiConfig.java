package com.pcstore.pcstore.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String BASIC_SCHEME_NAME = "basicAuth";

    @Bean
    public OpenAPI pcStoreOpenApi() {

        SecurityScheme basicAuth = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("basic");

        return new OpenAPI()
                .info(new Info()
                        .title("PC Store API")
                        .version("1.0")
                        .description("API для курсовой: товары, категории, сборки, корзина"))
                // ВАЖНО: мы ТОЛЬКО объявляем схему, но НЕ навешиваем её на все методы
                .components(new Components().addSecuritySchemes(BASIC_SCHEME_NAME, basicAuth));
    }
}
