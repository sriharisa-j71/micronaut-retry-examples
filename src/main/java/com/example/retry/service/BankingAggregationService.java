package com.example.retry.service;

import com.example.retry.config.ApiProperties;
import com.example.retry.model.CustomerSummary;
import jakarta.inject.Singleton;

@Singleton
public class BankingAggregationService {

    private final CustomerService customerService;
    private final AccountService accountService;
    private final RiskService riskService;
    private final ApiProperties properties;
    private final ApiResponseHandler responseHandler;

    public BankingAggregationService(CustomerService customerService,
                                     AccountService accountService,
                                     RiskService riskService,
                                     ApiProperties properties,
                                     ApiResponseHandler responseHandler) {
        this.customerService = customerService;
        this.accountService = accountService;
        this.riskService = riskService;
        this.properties = properties;
        this.responseHandler = responseHandler;
    }

    public CustomerSummary getCustomerSummary(String customerId) {
        var customer = responseHandler.unwrap(
                "customer-info",
                properties.getCustomer().getAcceptedStatuses(),
                customerService.fetchCustomer(customerId),
                body -> body.getData()
        );
        var account = responseHandler.unwrap(
                "account-info",
                properties.getAccount().getAcceptedStatuses(),
                accountService.fetchAccount(customerId),
                body -> body.getData()
        );
        var risk = responseHandler.unwrap(
                "risk-info",
                properties.getRisk().getAcceptedStatuses(),
                riskService.fetchRisk(customerId),
                body -> body.getData()
        );
        return new CustomerSummary(customerId, customer, account, risk);
    }
}
