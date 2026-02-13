package com.pcstore.pcstore.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "CategoryCreateRequest", description = "Запрос на создание категории (ADMIN)")
public class CategoryCreateRequest {

    @Schema(description = "Название категории", example = "GPU", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "name is required")
    @Size(max = 80, message = "name must be <= 80 chars")
    private String name;

    public CategoryCreateRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
