package com.pcstore.pcstore.config;

import com.pcstore.pcstore.controller.dto.ApiErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class SwaggerErrorResponsesConfig {

    @Bean
    public OpenApiCustomizer defaultErrorResponsesCustomizer() {
        return openApi -> {
            ensureApiErrorSchema(openApi);

            Content jsonContent = new Content().addMediaType(
                    "application/json",
                    new MediaType().schema(new io.swagger.v3.oas.models.media.Schema<>()
                            .$ref("#/components/schemas/" + ApiErrorResponse.class.getSimpleName()))
            );

            if (openApi.getPaths() == null) return;

            openApi.getPaths().values().forEach(pathItem ->
                    pathItem.readOperations().forEach(operation -> {

                        operation.getResponses().addApiResponse("400",
                                new ApiResponse().description("Bad Request / Validation failed").content(jsonContent));

                        operation.getResponses().addApiResponse("401",
                                new ApiResponse().description("Unauthorized").content(jsonContent));

                        operation.getResponses().addApiResponse("403",
                                new ApiResponse().description("Forbidden").content(jsonContent));

                        operation.getResponses().addApiResponse("409",
                                new ApiResponse().description("Conflict").content(jsonContent));
                    })
            );
        };
    }

    private void ensureApiErrorSchema(OpenAPI openApi) {
        if (openApi.getComponents() == null) {
            openApi.setComponents(new io.swagger.v3.oas.models.Components());
        }
        if (openApi.getComponents().getSchemas() == null) {
            openApi.getComponents().setSchemas(new java.util.LinkedHashMap<>());
        }

        String schemaName = ApiErrorResponse.class.getSimpleName();

        // Если уже есть — ничего не делаем
        if (openApi.getComponents().getSchemas().containsKey(schemaName)) {
            return;
        }

        // Генерим схему из класса и добавляем в components/schemas
        Map<String, io.swagger.v3.oas.models.media.Schema> schemas =
                ModelConverters.getInstance().read(ApiErrorResponse.class);

        // Обычно там будет ключ "ApiErrorResponse"
        schemas.forEach((name, schema) -> openApi.getComponents().addSchemas(name, schema));
    }
}
