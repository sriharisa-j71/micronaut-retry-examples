package com.example.retry.resource;

import com.example.retry.exception.DependencyResponseException;
import com.example.retry.model.BaseResponse;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.server.exceptions.ExceptionHandler;
import jakarta.inject.Singleton;

@Singleton
public class DependencyResponseExceptionHandler
        implements ExceptionHandler<DependencyResponseException, HttpResponse<BaseResponse<Void>>> {

    @Override
    public HttpResponse<BaseResponse<Void>> handle(HttpRequest request, DependencyResponseException exception) {
        return HttpResponse.status(HttpStatus.BAD_GATEWAY)
                .body(BaseResponse.error("DOWNSTREAM_UNEXPECTED_RESPONSE", exception.getMessage()));
    }
}
