package com.example.retry.service;

import com.example.retry.config.ApiProperties;
import com.example.retry.model.CustomerSummary;
import jakarta.inject.Singleton;

@Singleton
public class BankingAggregationService {

    private final CustomerGateway customerGateway;
    private final AccountGateway accountGateway;
    private final RiskGateway riskGateway;
    private final ApiProperties properties;
    private final ApiResponseHandler responseHandler;

    public BankingAggregationService(CustomerGateway customerGateway,
                                     AccountGateway accountGateway,
                                     RiskGateway riskGateway,
                                     ApiProperties properties,
                                     ApiResponseHandler responseHandler) {
        this.customerGateway = customerGateway;
        this.accountGateway = accountGateway;
        this.riskGateway = riskGateway;
        this.properties = properties;
        this.responseHandler = responseHandler;
    }

    public CustomerSummary getCustomerSummary(String customerId) {
        var customer = responseHandler.unwrap(
                "customer-info",
                properties.getCustomer().getAcceptedStatuses(),
                customerGateway.fetchCustomer(customerId),
                body -> body.getData()
        );
        var account = responseHandler.unwrap(
                "account-info",
                properties.getAccount().getAcceptedStatuses(),
                accountGateway.fetchAccount(customerId),
                body -> body.getData()
        );
        var risk = responseHandler.unwrap(
                "risk-info",
                properties.getRisk().getAcceptedStatuses(),
                riskGateway.fetchRisk(customerId),
                body -> body.getData()
        );
        return new CustomerSummary(customerId, customer, account, risk);
    }
}
