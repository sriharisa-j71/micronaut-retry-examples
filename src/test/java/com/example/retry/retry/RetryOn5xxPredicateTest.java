package com.example.retry.retry;

import com.example.retry.exception.RetryableDependencyException;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.http.exceptions.HttpStatusException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RetryOn5xxPredicateTest {

    private final RetryOn5xxPredicate predicate = new RetryOn5xxPredicate();

    @Test
    void retriesAny5xxExceptionType() {
        assertTrue(predicate.test(new RetryableDependencyException("customer-info", 500)));
        assertTrue(predicate.test(new HttpClientResponseException(
                "server error", HttpResponse.status(HttpStatus.SERVICE_UNAVAILABLE))));
        assertTrue(predicate.test(new HttpStatusException(HttpStatus.BAD_GATEWAY, "bad gateway")));
        assertTrue(predicate.test(new RuntimeException("wrapped",
                new HttpClientResponseException("gateway timeout",
                        HttpResponse.status(HttpStatus.GATEWAY_TIMEOUT)))));
    }

    @Test
    void doesNotRetryNon5xxOrUnrelatedExceptions() {
        assertFalse(predicate.test(new HttpClientResponseException(
                "not found", HttpResponse.status(HttpStatus.NOT_FOUND))));
        assertFalse(predicate.test(new HttpStatusException(HttpStatus.BAD_REQUEST, "bad request")));
        assertFalse(predicate.test(new RetryableDependencyException("customer-info", 400)));
        assertFalse(predicate.test(new IllegalStateException("unrelated")));
    }
}
