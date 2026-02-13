package com.pcstore.pcstore.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "CategoryUpdateRequest", description = "Запрос на обновление категории (ADMIN)")
public class CategoryUpdateRequest {

    @Schema(description = "Новое название категории", example = "Video Cards", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "name is required")
    @Size(max = 80, message = "name must be <= 80 chars")
    private String name;

    public CategoryUpdateRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
