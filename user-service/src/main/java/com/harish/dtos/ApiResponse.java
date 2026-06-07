package com.harish.dtos;

public record ApiResponse<T>(String message, T data) {

}
