package com.example.retry.config;

import io.micronaut.context.annotation.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.Map;

@ConfigurationProperties("app.discovery")
public class DiscoveryProperties {

    private String url;
    private String path = "/api/config/urls";
    private Map<String, String> responseUrlKeys = new LinkedHashMap<>();

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Map<String, String> getResponseUrlKeys() {
        return responseUrlKeys;
    }

    public void setResponseUrlKeys(Map<String, String> responseUrlKeys) {
        this.responseUrlKeys = responseUrlKeys;
    }
}
