package com.pcstore.pcstore.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(name = "ProductUpdateRequest", description = "Запрос на обновление товара (ADMIN)")
public class ProductUpdateRequest {

    @Schema(description = "Название товара", example = "RTX 4060 Ti", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "name is required")
    @Size(max = 120, message = "name must be <= 120 chars")
    private String name;

    @Schema(description = "Описание товара", example = "Обновленная версия", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @Size(max = 1000, message = "description must be <= 1000 chars")
    private String description;

    @Schema(description = "Цена товара", example = "17999.99", requiredMode = Schema.RequiredMode.REQUIRED)
    @Positive(message = "price must be > 0")
    private double price;

    @Schema(description = "ID категории (обязателен)", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "categoryId is required")
    private Long categoryId;

    public ProductUpdateRequest() {}

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
