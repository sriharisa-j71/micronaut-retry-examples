package com.example.retry.service;

import com.example.retry.client.risk.api.RiskApi;
import com.example.retry.client.risk.model.BaseResponse;
import io.github.resilience4j.micronaut.annotation.Retry;
import io.micronaut.http.HttpResponse;
import jakarta.inject.Singleton;

@Singleton
public class RiskGateway {

    private final RiskApi riskApi;
    private final ApiResponseHandler responseHandler;

    public RiskGateway(RiskApi riskApi,
                       ApiResponseHandler responseHandler) {
        this.riskApi = riskApi;
        this.responseHandler = responseHandler;
    }

    @Retry(name = "risk")
    public HttpResponse<BaseResponse> fetchRisk(String customerId) {
        return responseHandler.fetch(
                "risk-info",
                () -> riskApi.getRiskInfo(customerId)
        );
    }
}
