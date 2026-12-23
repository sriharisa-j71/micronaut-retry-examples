package com.example.retry.config;

import io.micronaut.context.annotation.ConfigurationProperties;

import java.util.LinkedHashSet;
import java.util.Set;

@ConfigurationProperties("app.downstream")
public class ApiProperties {

    private CustomerConfig customer = new CustomerConfig();
    private AccountConfig account = new AccountConfig();
    private RiskConfig risk = new RiskConfig();

    public CustomerConfig getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerConfig customer) {
        this.customer = customer;
    }

    public AccountConfig getAccount() {
        return account;
    }

    public void setAccount(AccountConfig account) {
        this.account = account;
    }

    public RiskConfig getRisk() {
        return risk;
    }

    public void setRisk(RiskConfig risk) {
        this.risk = risk;
    }

    public static class ApiConfig {

        private Set<Integer> acceptedStatuses = new LinkedHashSet<>();

        public Set<Integer> getAcceptedStatuses() {
            return acceptedStatuses;
        }

        public void setAcceptedStatuses(Set<Integer> acceptedStatuses) {
            this.acceptedStatuses = acceptedStatuses;
        }
    }

    @ConfigurationProperties("customer")
    public static class CustomerConfig extends ApiConfig {
    }

    @ConfigurationProperties("account")
    public static class AccountConfig extends ApiConfig {
    }

    @ConfigurationProperties("risk")
    public static class RiskConfig extends ApiConfig {
    }
}
