// src/main/java/com/pcstore/pcstore/controller/dto/RegisterRequest.java
package com.pcstore.pcstore.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "username is required")
    @Size(min = 3, max = 80, message = "username must be 3..80 chars")
    private String username;

    @NotBlank(message = "password is required")
    @Size(min = 4, max = 100, message = "password must be 4..100 chars")
    private String password;

    public RegisterRequest() {}

    public String getUsername() { return username; }
    public String getPassword() { return password; }

    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
}
