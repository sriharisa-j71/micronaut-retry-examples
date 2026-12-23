# Micronaut Retry Sample

A Micronaut service that builds a customer summary by calling customer, account, and risk APIs. It demonstrates service URL discovery, OpenAPI generated HTTP clients, and per downstream retry policies using Resilience4j.

## Requirements

- Java 25
- Maven 3.9 or newer

## Run

Start the service with Maven:

```bash
mvn mn:run
```

The server listens on port `8090` by default. The root route (`/`) serves a small welcome page. To retrieve a summary, call:

```bash
curl http://localhost:8090/api/banking/customers/123/summary
```

The response combines the customer, account, and risk data returned by the three downstream services.

## Downstream discovery and configuration

On the first downstream call, the app requests `GET /api/config/urls` from the discovery service. By default, the discovery base URL is `http://localhost:18089`; its JSON response must include these URL keys:

```json
{
  "customer-api-url": "http://localhost:18090",
  "account-api-url": "http://localhost:18091",
  "risk-api-url": "http://localhost:18092"
}
```

Each URL is the base URL for that API. The discovered values are cached for the lifetime of the application. Override the discovery base URL with the `wiremock.url` system property or environment variable (for example, `WIREMOCK_URL=http://localhost:18089`). The discovery path and URL-key mapping are configured in `src/main/resources/application.yaml` under `app.discovery`.

Accepted HTTP statuses are also configured there:

| API | Accepted statuses |
| --- | --- |
| Customer | `200` |
| Account | `200`, `206` |
| Risk | `200`, `202` |

An unaccepted response status is returned as a downstream error. A `5xx` response is retryable.

## Retry behavior

Resilience4j applies an explicitly configured retry policy to each downstream gateway; there is no shared `default` retry configuration. Each allows up to **4 total attempts** (the initial request plus at most 3 retries) and retries exceptions only when `RetryOn5xxPredicate` finds an HTTP `5xx` status. The predicate checks the exception and its causes, including the application's retryable dependency exception. Customer and risk retries wait **50 ms** between attempts. Account retries wait **50 ms** for `5xx` errors, while retries triggered by `204` responses have no delay.

Customer and account also have result predicates:

| Gateway | Retry on exception | Retry on response status |
| --- | --- | --- |
| Customer | `5xx` | `206` (`RetryOn206Predicate`) |
| Account | `5xx` | `204` (`RetryOn204Predicate`) |
| Risk | `5xx` | None |

These result predicates run on the `HttpResponse` returned by the gateway. A response status can therefore trigger a retry even when it is a `2xx` status. Once retries stop, the aggregation layer separately checks each API's accepted statuses (`customer: 200`, `account: 200/206`, `risk: 200/202`). For example, account `206` is accepted, while customer `206` is retried and then is not an accepted final status if it persists. Other `4xx` responses and unaccepted statuses do not trigger retries. Exhausted `5xx` retries are reported as downstream unavailable; other unexpected responses are reported as downstream unexpected response.

### Retry tests

The retry behavior is covered at the gateway and HTTP endpoint levels:

- `GatewayRetryTest` uses WireMock to check customer retries on `5xx` and `206`, account retries on `204`, no retry on a customer `4xx`, and the four-attempt limit for persistent `5xx` errors.
- `GatewayMockitoRetryTest` checks the same gateway decisions with mocked generated clients, including retrying `5xx` exceptions, retrying the `206`/`204` results, and stopping after four attempts.
- `BankingResourceRetryTest` exercises the public summary endpoint with WireMock. It verifies retries and request counts for customer, account, and risk; accepted response aggregation; non-retryable `4xx` and unaccepted `2xx` handling; and the exhausted-retry `502 Bad Gateway` error response.
- `RetryOn5xxPredicateTest` covers the exception predicate directly.

WireMock scenarios and response bodies for these integration tests are in `src/test/resources/wiremock/mappings` and `src/test/resources/wiremock/__files`.

## Tests

Run the Maven test suite:

```bash
mvn test
```

Integration tests use WireMock fixtures under `src/test/resources/wiremock` to exercise successful responses, retry scenarios, and downstream errors without requiring live APIs.

## Build

```bash
mvn package
```

The Maven build generates the downstream HTTP clients from the OpenAPI specifications in `src/main/resources/openapi`.
