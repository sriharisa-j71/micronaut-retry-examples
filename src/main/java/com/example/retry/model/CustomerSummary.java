package com.example.retry.model;

import com.example.retry.client.account.model.AccountInfo;
import com.example.retry.client.customer.model.CustomerInfo;
import com.example.retry.client.risk.model.RiskInfo;
import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record CustomerSummary(
        String customerId,
        CustomerInfo customer,
        AccountInfo account,
        RiskInfo risk
) {
}
