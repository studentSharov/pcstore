// src/main/java/com/pcstore/pcstore/controller/dto/ApiErrorResponse.java
package com.pcstore.pcstore.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(name = "ApiErrorResponse", description = "Единый формат ошибки API")
public class ApiErrorResponse {

    @Schema(description = "Время ошибки", example = "2026-02-11T02:29:25.2122846")
    private LocalDateTime timestamp;

    @Schema(description = "HTTP статус", example = "400")
    private int status;

    @Schema(description = "Короткое описание ошибки", example = "Validation failed")
    private String error;

    @Schema(description = "Сообщение (опционально)", example = "Category not found: 2",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String message;

    @Schema(description = "Ошибки по полям (для валидации)", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Map<String, String> fields;

    public ApiErrorResponse() {}

    public ApiErrorResponse(LocalDateTime timestamp, int status, String error, String message, Map<String, String> fields) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.fields = fields;
    }

    public static ApiErrorResponse validation(Map<String, String> fields) {
        return new ApiErrorResponse(LocalDateTime.now(), 400, "Validation failed", null, fields);
    }

    public static ApiErrorResponse badRequest(String message) {
        return new ApiErrorResponse(LocalDateTime.now(), 400, "Bad request", message, null);
    }

    public static ApiErrorResponse unauthorized(String message) {
        return new ApiErrorResponse(LocalDateTime.now(), 401, "Unauthorized", message, null);
    }

    public static ApiErrorResponse forbidden(String message) {
        return new ApiErrorResponse(LocalDateTime.now(), 403, "Forbidden", message, null);
    }

    public static ApiErrorResponse conflict(String message) {
        return new ApiErrorResponse(LocalDateTime.now(), 409, "Conflict", message, null);
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public Map<String, String> getFields() { return fields; }

    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public void setStatus(int status) { this.status = status; }
    public void setError(String error) { this.error = error; }
    public void setMessage(String message) { this.message = message; }
    public void setFields(Map<String, String> fields) { this.fields = fields; }
}
