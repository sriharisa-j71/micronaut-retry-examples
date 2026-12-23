package com.example.retry.retry;

import io.micronaut.http.HttpResponse;

import java.util.function.Predicate;

public class RetryOn204Predicate implements Predicate<Object> {

    @Override
    public boolean test(Object result) {
        return result instanceof HttpResponse<?> response && response.getStatus().getCode() == 204;
    }
}
