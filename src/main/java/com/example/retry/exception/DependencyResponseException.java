package com.example.retry.exception;

public class DependencyResponseException extends RuntimeException {

    private final String api;
    private final int status;

    public DependencyResponseException(String api, int status, String message) {
        super("Downstream API '%s' returned non-retryable status %d: %s".formatted(api, status, message));
        this.api = api;
        this.status = status;
    }

    public DependencyResponseException(String api, int status, String message, Throwable cause) {
        super("Downstream API '%s' returned non-retryable status %d: %s".formatted(api, status, message), cause);
        this.api = api;
        this.status = status;
    }

    public String getApi() {
        return api;
    }

    public int getStatus() {
        return status;
    }
}
