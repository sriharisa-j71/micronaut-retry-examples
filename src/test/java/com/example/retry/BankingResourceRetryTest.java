package com.example.retry;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.micronaut.context.annotation.Property;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@MicronautTest
@Property(name = "wiremock.url", value = "http://localhost:18089")
class BankingResourceRetryTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().port(18089).usingFilesUnderClasspath("wiremock"))
            .build();

    private static final String CUSTOMER_ID = "CUST-1001";
    private static final String SUMMARY_URL = "/api/banking/customers/" + CUSTOMER_ID + "/summary";
    private static final String CUSTOMER_PATH = "/api/customers/" + CUSTOMER_ID;
    private static final String ACCOUNT_PATH = "/api/accounts?customerId=" + CUSTOMER_ID;
    private static final String RISK_PATH = "/api/risk/" + CUSTOMER_ID;

    @Inject
    @Client("/")
    HttpClient httpClient;

    @BeforeEach
    void setUp() {
        wireMock.resetRequests();
        wireMock.resetScenarios();
    }

    @Test
    void returnsWelcomePage() {
        HttpResponse<String> response = httpClient.toBlocking().exchange(HttpRequest.GET("/"), String.class);

        assertEquals(HttpStatus.OK, response.getStatus());
        assertTrue(response.body().contains("Micronaut Retry Sample"));
    }

    @Test
    void returnsAggregatedSummaryWhenApisReturnTheirAccepted2xxStatuses() {
        HttpResponse<Map> response = httpClient.toBlocking().exchange(HttpRequest.GET(SUMMARY_URL), Map.class);

        assertEquals(HttpStatus.OK, response.getStatus());
        Map<String, Object> body = response.body();
        assertNotNull(body);
        assertEquals("SUCCESS", body.get("status"));
        assertEquals("Customer summary retrieved", body.get("message"));

        Map<String, Object> data = (Map<String, Object>) body.get("data");
        assertEquals(CUSTOMER_ID, data.get("customerId"));
        assertEquals("Ada Lovelace", ((Map<String, Object>) data.get("customer")).get("fullName"));
        assertEquals("ACC-9001", ((Map<String, Object>) data.get("account")).get("accountNumber"));
        assertEquals("LOW", ((Map<String, Object>) data.get("risk")).get("riskLevel"));

        wireMock.verify(1, getRequestedFor(urlEqualTo(CUSTOMER_PATH)));
        wireMock.verify(1, getRequestedFor(urlEqualTo(ACCOUNT_PATH)));
        wireMock.verify(1, getRequestedFor(urlEqualTo(RISK_PATH)));
    }

    @Test
    void retriesCustomerInfoOn5xxAndSucceeds() {
        wireMock.setScenarioState("customer-retry", "customer-retry-1");

        HttpResponse<Map> response = httpClient.toBlocking().exchange(HttpRequest.GET(SUMMARY_URL), Map.class);

        assertEquals(HttpStatus.OK, response.getStatus());
        wireMock.verify(3, getRequestedFor(urlEqualTo(CUSTOMER_PATH)));
        wireMock.verify(1, getRequestedFor(urlEqualTo(ACCOUNT_PATH)));
        wireMock.verify(1, getRequestedFor(urlEqualTo(RISK_PATH)));
    }

    @Test
    void retriesCustomerInfoOn206AndSucceeds() {
        wireMock.setScenarioState("customer-status-retry", "customer-status-retry-1");

        HttpResponse<Map> response = httpClient.toBlocking().exchange(HttpRequest.GET(SUMMARY_URL), Map.class);

        assertEquals(HttpStatus.OK, response.getStatus());
        wireMock.verify(2, getRequestedFor(urlEqualTo(CUSTOMER_PATH)));
        wireMock.verify(1, getRequestedFor(urlEqualTo(ACCOUNT_PATH)));
        wireMock.verify(1, getRequestedFor(urlEqualTo(RISK_PATH)));
    }

    @Test
    void retriesAccountInfoOn204AndSucceeds() {
        wireMock.setScenarioState("account-status-retry", "account-status-retry-1");

        HttpResponse<Map> response = httpClient.toBlocking().exchange(HttpRequest.GET(SUMMARY_URL), Map.class);

        assertEquals(HttpStatus.OK, response.getStatus());
        wireMock.verify(1, getRequestedFor(urlEqualTo(CUSTOMER_PATH)));
        wireMock.verify(2, getRequestedFor(urlEqualTo(ACCOUNT_PATH)));
        wireMock.verify(1, getRequestedFor(urlEqualTo(RISK_PATH)));
    }

    @Test
    void retriesAccountInfoOn5xxAndSucceeds() {
        wireMock.setScenarioState("account-retry", "account-retry-1");

        HttpResponse<Map> response = httpClient.toBlocking().exchange(HttpRequest.GET(SUMMARY_URL), Map.class);

        assertEquals(HttpStatus.OK, response.getStatus());
        wireMock.verify(1, getRequestedFor(urlEqualTo(CUSTOMER_PATH)));
        wireMock.verify(3, getRequestedFor(urlEqualTo(ACCOUNT_PATH)));
        wireMock.verify(1, getRequestedFor(urlEqualTo(RISK_PATH)));
    }

    @Test
    void retriesRiskInfoOn5xxAndSucceeds() {
        wireMock.setScenarioState("risk-retry", "risk-retry-1");

        HttpResponse<Map> response = httpClient.toBlocking().exchange(HttpRequest.GET(SUMMARY_URL), Map.class);

        assertEquals(HttpStatus.OK, response.getStatus());
        wireMock.verify(1, getRequestedFor(urlEqualTo(CUSTOMER_PATH)));
        wireMock.verify(1, getRequestedFor(urlEqualTo(ACCOUNT_PATH)));
        wireMock.verify(3, getRequestedFor(urlEqualTo(RISK_PATH)));
    }

    @Test
    void doesNotRetry4xxResponses() {
        wireMock.setScenarioState("customer-4xx", "active");

        HttpClientResponseException exception = assertThrows(
                HttpClientResponseException.class,
                () -> httpClient.toBlocking().exchange(HttpRequest.GET(SUMMARY_URL), Map.class)
        );

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatus());
        Map<String, Object> error = (Map<String, Object>) exception.getResponse().getBody(Map.class).orElseThrow();
        assertEquals("DOWNSTREAM_UNEXPECTED_RESPONSE", error.get("status"));

        wireMock.verify(1, getRequestedFor(urlEqualTo(CUSTOMER_PATH)));
        wireMock.verify(0, getRequestedFor(urlEqualTo(ACCOUNT_PATH)));
        wireMock.verify(0, getRequestedFor(urlEqualTo(RISK_PATH)));
    }

    @Test
    void treatsUnaccepted2xxAsApiSpecificErrorWithoutRetry() {
        wireMock.setScenarioState("account-201", "active");

        HttpClientResponseException exception = assertThrows(
                HttpClientResponseException.class,
                () -> httpClient.toBlocking().exchange(HttpRequest.GET(SUMMARY_URL), Map.class)
        );

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatus());
        Map<String, Object> error = (Map<String, Object>) exception.getResponse().getBody(Map.class).orElseThrow();
        assertEquals("DOWNSTREAM_UNEXPECTED_RESPONSE", error.get("status"));
        assertTrue(((String) error.get("message")).contains("account-info"));

        wireMock.verify(1, getRequestedFor(urlEqualTo(CUSTOMER_PATH)));
        wireMock.verify(1, getRequestedFor(urlEqualTo(ACCOUNT_PATH)));
        wireMock.verify(0, getRequestedFor(urlEqualTo(RISK_PATH)));
    }

    @Test
    void stopsRetryingAfterMaxRetriesAndReturnsBadGateway() {
        wireMock.setScenarioState("customer-exhausted", "active");

        HttpClientResponseException exception = assertThrows(
                HttpClientResponseException.class,
                () -> httpClient.toBlocking().exchange(HttpRequest.GET(SUMMARY_URL), Map.class)
        );

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatus());
        Map<String, Object> error = (Map<String, Object>) exception.getResponse().getBody(Map.class).orElseThrow();
        assertEquals("DOWNSTREAM_UNAVAILABLE", error.get("status"));

        wireMock.verify(4, getRequestedFor(urlEqualTo(CUSTOMER_PATH)));
        wireMock.verify(0, getRequestedFor(urlEqualTo(ACCOUNT_PATH)));
        wireMock.verify(0, getRequestedFor(urlEqualTo(RISK_PATH)));
    }
}
