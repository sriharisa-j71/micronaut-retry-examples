package com.example.retry.service;

import com.example.retry.config.DiscoveryProperties;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.client.HttpClient;
import jakarta.inject.Singleton;

import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Singleton
public class EndPointProvider {

    private final DiscoveryProperties properties;
    private volatile Map<String, String> discoveredUrls;

    public EndPointProvider(DiscoveryProperties properties) {
        this.properties = properties;
    }

    public URI getEndpoint(String serviceId) {
        String responseKey = properties.getResponseUrlKeys().get(serviceId);
        if (responseKey == null || responseKey.isBlank()) {
            throw new IllegalStateException("No discovery response URL key configured for service '" + serviceId + "'");
        }

        String url = loadDiscoveredUrls().get(responseKey);
        if (url == null || url.isBlank()) {
            throw new IllegalStateException(
                    "Discovery response does not contain URL under key '" + responseKey + "' for service '" + serviceId + "'");
        }
        return URI.create(url);
    }

    private Map<String, String> loadDiscoveredUrls() {
        Map<String, String> current = discoveredUrls;
        if (current == null) {
            synchronized (this) {
                current = discoveredUrls;
                if (current == null) {
                    current = fetchDiscoveredUrls();
                    discoveredUrls = current;
                }
            }
        }
        return current;
    }

    private Map<String, String> fetchDiscoveredUrls() {
        try (HttpClient client = HttpClient.create(new URL(properties.getUrl()))) {
            HttpResponse<Map> response = client.toBlocking()
                    .exchange(HttpRequest.GET(properties.getPath()), Map.class);
            Map<?, ?> body = response.body();
            if (body == null) {
                throw new IllegalStateException("Discovery API returned an empty response body");
            }

            Map<String, String> urls = new LinkedHashMap<>();
            body.forEach((key, value) -> {
                if (key != null && value != null) {
                    urls.put(String.valueOf(key), String.valueOf(value));
                }
            });
            return Collections.unmodifiableMap(urls);
        } catch (Exception e) {
            if (e instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException("Failed to fetch downstream URLs from discovery API", e);
        }
    }
}
