package com.example.retry.service;

import com.example.retry.client.account.api.AccountsApi;
import com.example.retry.client.account.model.BaseResponse;
import io.github.resilience4j.micronaut.annotation.Retry;
import io.micronaut.http.HttpResponse;
import jakarta.inject.Singleton;

@Singleton
public class AccountGateway {

    private final AccountsApi accountsApi;
    private final ApiResponseHandler responseHandler;

    public AccountGateway(AccountsApi accountsApi,
                          ApiResponseHandler responseHandler) {
        this.accountsApi = accountsApi;
        this.responseHandler = responseHandler;
    }

    @Retry(name = "account")
    public HttpResponse<BaseResponse> fetchAccount(String customerId) {
        return responseHandler.fetch(
                "account-info",
                () -> accountsApi.getAccountInfo(customerId)
        );
    }
}
