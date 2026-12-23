package com.example.retry.model;

import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record BaseResponse<T>(String status, String message, T data) {

    public static <T> BaseResponse<T> success(String message, T data) {
        return new BaseResponse<>("SUCCESS", message, data);
    }

    public static <T> BaseResponse<T> error(String status, String message) {
        return new BaseResponse<>(status, message, null);
    }
}
