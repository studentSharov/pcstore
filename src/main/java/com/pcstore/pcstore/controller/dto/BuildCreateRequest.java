package com.pcstore.pcstore.controller.dto;

import jakarta.validation.constraints.Size;

public class BuildCreateRequest {

    @Size(max = 120, message = "name must be <= 120 chars")
    private String name;

    public BuildCreateRequest() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
