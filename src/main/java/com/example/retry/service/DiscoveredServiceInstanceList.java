package com.example.retry.service;

import io.micronaut.discovery.ServiceInstance;
import io.micronaut.discovery.ServiceInstanceList;

import java.util.List;

public class DiscoveredServiceInstanceList implements ServiceInstanceList {

    private final String serviceId;
    private final EndPointProvider endPointProvider;

    public DiscoveredServiceInstanceList(String serviceId, EndPointProvider endPointProvider) {
        this.serviceId = serviceId;
        this.endPointProvider = endPointProvider;
    }

    @Override
    public String getID() {
        return serviceId;
    }

    @Override
    public List<ServiceInstance> getInstances() {
        return List.of(ServiceInstance.of(serviceId, endPointProvider.getEndpoint(serviceId)));
    }
}
