package com.example.retry.service;

import com.example.retry.client.customer.api.CustomersApi;
import com.example.retry.client.customer.model.BaseResponse;
import io.github.resilience4j.micronaut.annotation.Retry;
import io.micronaut.http.HttpResponse;
import jakarta.inject.Singleton;

@Singleton
public class CustomerService {

    private final CustomersApi customersApi;
    private final ApiResponseHandler responseHandler;

    public CustomerService(CustomersApi customersApi,
                           ApiResponseHandler responseHandler) {
        this.customersApi = customersApi;
        this.responseHandler = responseHandler;
    }

    @Retry(name = "customer")
    public HttpResponse<BaseResponse> fetchCustomer(String customerId) {
        return responseHandler.fetch(
                "customer-info",
                () -> customersApi.getCustomerInfo(customerId)
        );
    }
}
