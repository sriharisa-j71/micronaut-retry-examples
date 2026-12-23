package com.example.retry.service;

import com.example.retry.exception.DependencyResponseException;
import com.example.retry.exception.RetryableDependencyException;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import jakarta.inject.Singleton;

import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

@Singleton
public class ApiResponseHandler {

    public <B> HttpResponse<B> fetch(String api, Supplier<HttpResponse<B>> call) {
        try {
            HttpResponse<B> response = call.get();
            int status = response.getStatus().getCode();
            if (is5xx(status)) {
                throw new RetryableDependencyException(api, status);
            }
            if (status < 200 || status > 299) {
                throw new DependencyResponseException(api, status, "unexpected status for this API");
            }
            return response;
        } catch (HttpClientResponseException e) {
            int status = e.getStatus().getCode();
            if (is5xx(status)) {
                throw new RetryableDependencyException(api, status, e);
            }
            throw new DependencyResponseException(api, status, e.getMessage(), e);
        }
    }

    public <B, T> T unwrap(String api,
                           Set<Integer> acceptedStatuses,
                           HttpResponse<B> response,
                           Function<B, T> extractor) {
        int status = response.getStatus().getCode();
        if (!acceptedStatuses.contains(status)) {
            throw new DependencyResponseException(api, status, "unexpected status for this API");
        }
        B body = response.body();
        if (body == null) {
            throw new DependencyResponseException(api, status, "empty response body");
        }
        return extractor.apply(body);
    }

    private static boolean is5xx(int status) {
        return status >= 500 && status <= 599;
    }
}
