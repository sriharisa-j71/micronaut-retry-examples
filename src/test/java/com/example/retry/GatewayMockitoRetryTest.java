package com.example.retry;

import com.example.retry.client.account.api.AccountsApi;
import com.example.retry.client.account.model.BaseResponse;
import com.example.retry.client.customer.api.CustomersApi;
import com.example.retry.exception.DependencyResponseException;
import com.example.retry.exception.RetryableDependencyException;
import com.example.retry.retry.AccountRetryIntervalBiFunction;
import com.example.retry.service.AccountGateway;
import com.example.retry.service.CustomerGateway;
import io.github.resilience4j.core.functions.Either;
import io.micronaut.context.ApplicationContext;
import io.micronaut.context.env.Environment;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GatewayMockitoRetryTest {

    private static final String CUSTOMER_ID = "CUST-1001";

    private ApplicationContext context;
    private CustomersApi customersApi;
    private AccountsApi accountsApi;
    private CustomerGateway customerGateway;
    private AccountGateway accountGateway;

    @BeforeEach
    void setUp() {
        context = ApplicationContext.builder()
                .environments(Environment.TEST)
                .properties(Map.of(
                        "test.mock-clients", "true",
                        "micronaut.server.enabled", "false"
                ))
                .start();
        customersApi = context.getBean(CustomersApi.class);
        accountsApi = context.getBean(AccountsApi.class);
        customerGateway = context.getBean(CustomerGateway.class);
        accountGateway = context.getBean(AccountGateway.class);
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    void retries5xxAndSucceeds() {
        when(customersApi.getCustomerInfo(CUSTOMER_ID))
                .thenThrow(serverError())
                .thenThrow(serverError())
                .thenReturn(HttpResponse.ok(mock(com.example.retry.client.customer.model.BaseResponse.class)));

        HttpResponse<?> response = customerGateway.fetchCustomer(CUSTOMER_ID);

        assertEquals(HttpStatus.OK, response.getStatus());
        verify(customersApi, times(3)).getCustomerInfo(CUSTOMER_ID);
    }

    @Test
    void retriesCustomer206Result() {
        when(customersApi.getCustomerInfo(CUSTOMER_ID))
                .thenReturn(HttpResponse.status(HttpStatus.PARTIAL_CONTENT)
                        .body(mock(com.example.retry.client.customer.model.BaseResponse.class)))
                .thenReturn(HttpResponse.ok(mock(com.example.retry.client.customer.model.BaseResponse.class)));

        HttpResponse<?> response = customerGateway.fetchCustomer(CUSTOMER_ID);

        assertEquals(HttpStatus.OK, response.getStatus());
        verify(customersApi, times(2)).getCustomerInfo(CUSTOMER_ID);
    }

    @Test
    void retriesAccount204Result() {
        when(accountsApi.getAccountInfo(CUSTOMER_ID))
                .thenReturn(HttpResponse.status(HttpStatus.NO_CONTENT)
                        .body(mock(BaseResponse.class)))
                .thenReturn(HttpResponse.status(HttpStatus.PARTIAL_CONTENT)
                        .body(mock(BaseResponse.class)));

        HttpResponse<?> response = accountGateway.fetchAccount(CUSTOMER_ID);

        assertEquals(HttpStatus.PARTIAL_CONTENT, response.getStatus());
        verify(accountsApi, times(2)).getAccountInfo(CUSTOMER_ID);
    }

    @Test
    void retriesAccount5xx() {
        when(accountsApi.getAccountInfo(CUSTOMER_ID))
                .thenThrow(serverError())
                .thenReturn(HttpResponse.ok(mock(BaseResponse.class)));

        HttpResponse<?> response = accountGateway.fetchAccount(CUSTOMER_ID);

        assertEquals(HttpStatus.OK, response.getStatus());
        verify(accountsApi, times(2)).getAccountInfo(CUSTOMER_ID);
    }

    @Test
    void accountRetryIntervalSkipsBackoffFor204AndKeepsItForExceptions() {
        HttpResponse<?> noContent = mock(HttpResponse.class);
        when(noContent.getStatus()).thenReturn(HttpStatus.NO_CONTENT);
        AccountRetryIntervalBiFunction interval = new AccountRetryIntervalBiFunction();

        assertEquals(0L, interval.apply(1, Either.right(noContent)));
        assertEquals(50L, interval.apply(1, Either.left(serverError())));
    }

    @Test
    void doesNotRetry4xx() {
        when(customersApi.getCustomerInfo(CUSTOMER_ID)).thenThrow(clientError());

        assertThrows(DependencyResponseException.class, () -> customerGateway.fetchCustomer(CUSTOMER_ID));
        verify(customersApi, times(1)).getCustomerInfo(CUSTOMER_ID);
    }

    @Test
    void stopsAfterMaxAttempts() {
        when(customersApi.getCustomerInfo(CUSTOMER_ID)).thenThrow(serverError());

        assertThrows(RetryableDependencyException.class, () -> customerGateway.fetchCustomer(CUSTOMER_ID));
        verify(customersApi, times(4)).getCustomerInfo(CUSTOMER_ID);
    }

    private static HttpClientResponseException serverError() {
        return new HttpClientResponseException(
                "server error", HttpResponse.status(HttpStatus.SERVICE_UNAVAILABLE));
    }

    private static HttpClientResponseException clientError() {
        return new HttpClientResponseException(
                "bad request", HttpResponse.status(HttpStatus.BAD_REQUEST));
    }
}
