package com.pcstore.pcstore.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(name = "UpdateQuantityRequest", description = "Запрос на изменение количества позиции в корзине")
public class UpdateQuantityRequest {

    @Schema(description = "Новое количество (минимум 1)", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "quantity is required")
    @Min(value = 1, message = "quantity must be >= 1")
    private Integer quantity;

    public UpdateQuantityRequest() {}

    public UpdateQuantityRequest(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
