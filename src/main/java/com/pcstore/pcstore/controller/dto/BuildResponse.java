package com.pcstore.pcstore.controller.dto;

import java.time.LocalDateTime;
import java.util.List;

public class BuildResponse {

    private Long id;
    private String name;
    private String ownerUsername;
    private LocalDateTime createdAt;
    private List<BuildItemResponse> items;
    private double total;
    private boolean ready;
    private List<String> issues;

    public BuildResponse() {}

    public BuildResponse(Long id, String name, String ownerUsername, LocalDateTime createdAt,
                         List<BuildItemResponse> items, double total, boolean ready, List<String> issues) {
        this.id = id;
        this.name = name;
        this.ownerUsername = ownerUsername;
        this.createdAt = createdAt;
        this.items = items;
        this.total = total;
        this.ready = ready;
        this.issues = issues;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getOwnerUsername() { return ownerUsername; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<BuildItemResponse> getItems() { return items; }
    public double getTotal() { return total; }
    public boolean isReady() { return ready; }
    public List<String> getIssues() { return issues; }
}
