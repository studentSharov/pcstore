package com.pcstore.pcstore.controller.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BuildItemUpsertRequest {

    @NotNull
    private Long productId;

    @Min(1)
    private Integer quantity;

    private String subType; // NVME/SATA/HDD (опц.)

    public BuildItemUpsertRequest() {}

    public Long getProductId() { return productId; }
    public Integer getQuantity() { return quantity; }
    public String getSubType() { return subType; }

    public void setProductId(Long productId) { this.productId = productId; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public void setSubType(String subType) { this.subType = subType; }
}
