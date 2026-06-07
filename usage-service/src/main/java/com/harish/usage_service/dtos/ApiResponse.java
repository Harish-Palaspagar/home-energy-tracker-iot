package com.harish.usage_service.dtos;

public record ApiResponse<T>(String message, T data) {
}
