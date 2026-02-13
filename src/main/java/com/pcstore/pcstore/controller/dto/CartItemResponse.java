package com.pcstore.pcstore.controller.dto;

import com.pcstore.pcstore.entity.Build;
import com.pcstore.pcstore.entity.Product;

public class CartItemResponse {

    private Long id;
    private String type; // "PRODUCT" | "BUILD"
    private int quantity;

    private Product product;
    private Build build;

    private double unitPrice;
    private double lineTotal;

    public CartItemResponse() {}

    public CartItemResponse(Long id, String type, int quantity,
                            Product product, Build build,
                            double unitPrice, double lineTotal) {
        this.id = id;
        this.type = type;
        this.quantity = quantity;
        this.product = product;
        this.build = build;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public Product getProduct() {
        return product;
    }

    public Build getBuild() {
        return build;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getLineTotal() {
        return lineTotal;
    }
}