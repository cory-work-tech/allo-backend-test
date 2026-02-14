package com.vii.idragregator.strategy;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

/**
 * @author Luthfi Aryarizki
 * @date Created on 2026/02/14 at 09:00 p.m
 */
@Slf4j
@Component("latest_idr_rates")
public class LatestRatesStrategy implements IDRDataFetcher{

    @Value("${app.github-username}")
    private String githubUsername;

    @Autowired
    private WebClient webClient;

    @Override
    public Object fetch() {
        Map<String, Object> response = webClient.get()
                .uri("/latest?base=IDR")
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        double spreadFactor = calculateSpreadFactor(githubUsername);

        Map<String, Double> rates = (Map<String, Double>) response.get("rates");
        double rateUsd = rates.get("USD");

        double buySpreadIdr = (1 / rateUsd) * (1 + spreadFactor);

        response.put("USD_BuySpread_IDR", buySpreadIdr);
        response.put("spread_factor_used", spreadFactor);

        return response;
    }

    private double calculateSpreadFactor(String username) {
        int sum = username.toLowerCase().chars().sum();
        return (sum % 1000) / 100000.0;
    }

    @Override
    public String getResourceType() {
        return "latest_idr_rates";
    }
}
