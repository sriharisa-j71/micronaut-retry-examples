package com.example.retry.retry;

import io.github.resilience4j.core.IntervalBiFunction;
import io.github.resilience4j.core.functions.Either;
import io.micronaut.http.HttpResponse;

public class AccountRetryIntervalBiFunction implements IntervalBiFunction<Object> {

    private static final long RETRY_DELAY_MILLIS = 50;

    @Override
    public Long apply(Integer attempt, Either<Throwable, Object> either) {
        if (either.isRight()
                && either.get() instanceof HttpResponse<?> response
                && response.getStatus().getCode() == 204) {
            return 0L;
        }
        return RETRY_DELAY_MILLIS;
    }
}
