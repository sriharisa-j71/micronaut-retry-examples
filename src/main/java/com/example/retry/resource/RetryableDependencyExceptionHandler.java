package com.example.retry.resource;

import com.example.retry.exception.RetryableDependencyException;
import com.example.retry.model.BaseResponse;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.server.exceptions.ExceptionHandler;
import jakarta.inject.Singleton;

@Singleton
public class RetryableDependencyExceptionHandler
        implements ExceptionHandler<RetryableDependencyException, HttpResponse<BaseResponse<Void>>> {

    @Override
    public HttpResponse<BaseResponse<Void>> handle(HttpRequest request, RetryableDependencyException exception) {
        return HttpResponse.status(HttpStatus.BAD_GATEWAY)
                .body(BaseResponse.error("DOWNSTREAM_UNAVAILABLE", exception.getMessage()));
    }
}
