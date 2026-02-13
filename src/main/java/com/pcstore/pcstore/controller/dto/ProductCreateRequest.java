package com.pcstore.pcstore.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(name = "ProductCreateRequest", description = "Запрос на создание товара (ADMIN)")
public class ProductCreateRequest {

    @Schema(description = "Название товара", example = "RTX 4060", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "name is required")
    @Size(max = 120, message = "name must be <= 120 chars")
    private String name;

    @Schema(description = "Описание товара", example = "Видеокарта для игр", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @Size(max = 1000, message = "description must be <= 1000 chars")
    private String description;

    @Schema(description = "Цена товара", example = "15999.99", requiredMode = Schema.RequiredMode.REQUIRED)
    @Positive(message = "price must be > 0")
    private double price;

    @Schema(description = "ID категории (обязателен)", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "categoryId is required")
    private Long categoryId;

    public ProductCreateRequest() {
    }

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
