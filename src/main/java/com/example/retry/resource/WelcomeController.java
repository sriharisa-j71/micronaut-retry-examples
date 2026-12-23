package com.example.retry.resource;

import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Produces;
import io.micronaut.views.View;

import java.util.Map;

@Controller("/")
public class WelcomeController {

    @Get
    @Produces(MediaType.TEXT_HTML)
    @View("welcome")
    public Map<String, Object> index() {
        return Map.of(
                "title", "Micronaut Retry Sample",
                "customerId", "CUST-1001",
                "port", 8090
        );
    }
}
