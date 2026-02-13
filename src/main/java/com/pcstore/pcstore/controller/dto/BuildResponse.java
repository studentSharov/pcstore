package com.pcstore.pcstore.controller.dto;

import com.pcstore.pcstore.entity.Product;

import java.time.LocalDateTime;
import java.util.List;

public class BuildResponse {

    private Long id;
    private String name;
    private LocalDateTime createdAt;
    private List<Product> products;
    private double totalPrice;
    private String version;

    public BuildResponse() {
    }

    public BuildResponse(Long id, String name, LocalDateTime createdAt,
                         List<Product> products, double totalPrice) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt;
        this.products = products;
        this.totalPrice = totalPrice;
        this.version = "BUILD_RESPONSE_V2_OK";
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Product> getProducts() {
        return products;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public String getVersion() {
        return version;
    }
}