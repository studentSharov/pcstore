package com.pcstore.pcstore.controller.dto;

import java.time.LocalDateTime;
import java.util.List;

public class CartResponse {

    private Long id;
    private String ownerUsername;
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<CartItemResponse> items;
    private double totalPrice;

    public CartResponse() {}

    public CartResponse(Long id, String ownerUsername, String status,
                        LocalDateTime createdAt, LocalDateTime updatedAt,
                        List<CartItemResponse> items, double totalPrice) {
        this.id = id;
        this.ownerUsername = ownerUsername;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.items = items;
        this.totalPrice = totalPrice;
    }

    public Long getId() {
        return id;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<CartItemResponse> getItems() {
        return items;
    }

    public double getTotalPrice() {
        return totalPrice;
    }
}