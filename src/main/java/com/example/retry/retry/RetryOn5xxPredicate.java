package com.example.retry.retry;

import com.example.retry.exception.RetryableDependencyException;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.http.exceptions.HttpStatusException;

import java.util.function.Predicate;

public class RetryOn5xxPredicate implements Predicate<Throwable> {

    @Override
    public boolean test(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof RetryableDependencyException e && is5xx(e.getStatus())) {
                return true;
            }
            if (current instanceof HttpClientResponseException e && is5xx(e.getStatus())) {
                return true;
            }
            if (current instanceof HttpStatusException e && is5xx(e.getStatus())) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private static boolean is5xx(HttpStatus status) {
        return status != null && is5xx(status.getCode());
    }

    private static boolean is5xx(int status) {
        return status >= 500 && status <= 599;
    }
}
