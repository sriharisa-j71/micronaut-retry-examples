package com.example.retry.service;

import io.micronaut.context.annotation.Factory;
import io.micronaut.discovery.ServiceInstanceList;
import jakarta.inject.Named;
import jakarta.inject.Singleton;

@Factory
public class ServiceInstanceListFactory {

    @Singleton
    @Named("customer-info")
    ServiceInstanceList customerInfoServiceInstances(EndPointProvider endPointProvider) {
        return new DiscoveredServiceInstanceList("customer-info", endPointProvider);
    }

    @Singleton
    @Named("account-info")
    ServiceInstanceList accountInfoServiceInstances(EndPointProvider endPointProvider) {
        return new DiscoveredServiceInstanceList("account-info", endPointProvider);
    }

    @Singleton
    @Named("risk-info")
    ServiceInstanceList riskInfoServiceInstances(EndPointProvider endPointProvider) {
        return new DiscoveredServiceInstanceList("risk-info", endPointProvider);
    }
}
