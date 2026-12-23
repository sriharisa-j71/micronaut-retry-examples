package com.example.retry.resource;

import com.example.retry.model.BaseResponse;
import com.example.retry.model.CustomerSummary;
import com.example.retry.service.BankingAggregationService;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;

@Controller("/api/banking")
@ExecuteOn(TaskExecutors.BLOCKING)
public class BankingResource {

    private final BankingAggregationService aggregationService;

    public BankingResource(BankingAggregationService aggregationService) {
        this.aggregationService = aggregationService;
    }

    @Get("/customers/{customerId}/summary")
    public BaseResponse<CustomerSummary> getCustomerSummary(@PathVariable String customerId) {
        return BaseResponse.success("Customer summary retrieved", aggregationService.getCustomerSummary(customerId));
    }
}
