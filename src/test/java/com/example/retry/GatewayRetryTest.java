package com.example.retry;

import com.example.retry.exception.DependencyResponseException;
import com.example.retry.exception.RetryableDependencyException;
import com.example.retry.service.AccountGateway;
import com.example.retry.service.CustomerGateway;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.micronaut.context.annotation.Property;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@MicronautTest
@Property(name = "wiremock.url", value = "http://localhost:18090")
class GatewayRetryTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().port(18090).usingFilesUnderClasspath("wiremock"))
            .build();

    private static final String CUSTOMER_ID = "CUST-1001";
    private static final String CUSTOMER_PATH = "/api/customers/" + CUSTOMER_ID;
    private static final String ACCOUNT_PATH = "/api/accounts?customerId=" + CUSTOMER_ID;

    @Inject
    CustomerGateway customerGateway;

    @Inject
    AccountGateway accountGateway;

    @BeforeEach
    void setUp() {
        wireMock.resetRequests();
        wireMock.resetScenarios();
    }

    @Test
    void retriesCustomerGatewayOn5xx() {
        wireMock.setScenarioState("customer-retry", "customer-retry-1");

        HttpResponse<?> response = customerGateway.fetchCustomer(CUSTOMER_ID);

        assertEquals(HttpStatus.OK, response.getStatus());
        wireMock.verify(3, getRequestedFor(urlEqualTo(CUSTOMER_PATH)));
    }

    @Test
    void retriesCustomerGatewayOn206() {
        wireMock.setScenarioState("customer-status-retry", "customer-status-retry-1");

        HttpResponse<?> response = customerGateway.fetchCustomer(CUSTOMER_ID);

        assertEquals(HttpStatus.OK, response.getStatus());
        wireMock.verify(2, getRequestedFor(urlEqualTo(CUSTOMER_PATH)));
    }

    @Test
    void retriesAccountGatewayOn204() {
        wireMock.setScenarioState("account-status-retry", "account-status-retry-1");

        HttpResponse<?> response = accountGateway.fetchAccount(CUSTOMER_ID);

        assertEquals(HttpStatus.PARTIAL_CONTENT, response.getStatus());
        wireMock.verify(2, getRequestedFor(urlEqualTo(ACCOUNT_PATH)));
    }

    @Test
    void doesNotRetry4xxAtGatewayLevel() {
        wireMock.setScenarioState("customer-4xx", "active");

        assertThrows(DependencyResponseException.class, () -> customerGateway.fetchCustomer(CUSTOMER_ID));
        wireMock.verify(1, getRequestedFor(urlEqualTo(CUSTOMER_PATH)));
    }

    @Test
    void stopsRetryingAtGatewayLevelAfterMaxAttempts() {
        wireMock.setScenarioState("customer-exhausted", "active");

        assertThrows(RetryableDependencyException.class, () -> customerGateway.fetchCustomer(CUSTOMER_ID));
        wireMock.verify(4, getRequestedFor(urlEqualTo(CUSTOMER_PATH)));
    }
}
