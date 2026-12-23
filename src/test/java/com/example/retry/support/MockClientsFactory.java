package com.example.retry.support;

import com.example.retry.client.account.api.AccountsApi;
import com.example.retry.client.customer.api.CustomersApi;
import com.example.retry.client.risk.api.RiskApi;
import io.micronaut.context.annotation.Factory;
import io.micronaut.context.annotation.Replaces;
import io.micronaut.context.annotation.Requires;
import jakarta.inject.Singleton;

import static org.mockito.Mockito.mock;

@Factory
@Requires(property = "test.mock-clients", value = "true")
public class MockClientsFactory {

    @Singleton
    @Replaces(CustomersApi.class)
    CustomersApi customersApi() {
        return mock(CustomersApi.class);
    }

    @Singleton
    @Replaces(AccountsApi.class)
    AccountsApi accountsApi() {
        return mock(AccountsApi.class);
    }

    @Singleton
    @Replaces(RiskApi.class)
    RiskApi riskApi() {
        return mock(RiskApi.class);
    }
}
