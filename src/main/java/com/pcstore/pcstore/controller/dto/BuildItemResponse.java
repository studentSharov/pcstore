package com.pcstore.pcstore.controller.dto;

import com.pcstore.pcstore.entity.BuildSlotType;
import com.pcstore.pcstore.entity.Product;

public class BuildItemResponse {
    private Long id;
    private BuildSlotType slotType;
    private Product product;
    private int quantity;
    private String subType;

    public BuildItemResponse() {}

    public BuildItemResponse(Long id, BuildSlotType slotType, Product product, int quantity, String subType) {
        this.id = id;
        this.slotType = slotType;
        this.product = product;
        this.quantity = quantity;
        this.subType = subType;
    }

    public Long getId() { return id; }
    public BuildSlotType getSlotType() { return slotType; }
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public String getSubType() { return subType; }
}
