package com.example.retry.exception;

public class RetryableDependencyException extends RuntimeException {

    private final String api;
    private final int status;

    public RetryableDependencyException(String api, int status) {
        super("Downstream API '%s' returned retryable status %d".formatted(api, status));
        this.api = api;
        this.status = status;
    }

    public RetryableDependencyException(String api, int status, Throwable cause) {
        super("Downstream API '%s' returned retryable status %d".formatted(api, status), cause);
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
