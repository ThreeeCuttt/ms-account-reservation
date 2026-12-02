package com.example.currency.client.internal;

import com.example.currency.client.CurrencyClientException;
import com.example.currency.client.CurrencyService;
import com.example.currency.client.config.CurrencyClientProperties;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

@Slf4j
public class FeignCurrencyServiceImpl implements CurrencyService {

    private final FeignCurrencyClient feignClient;
    private final String apiKey;

    public FeignCurrencyServiceImpl(FeignCurrencyClient feignClient, CurrencyClientProperties props) {
        this.feignClient = feignClient;
        this.apiKey = props.getApiKey();
    }

    @Override
    @Retry(name = "currencyClient")
    @CircuitBreaker(name = "currencyClient", fallbackMethod = "fallbackRate")
    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        log.debug("Feign: requesting exchange rate from {} to {}", fromCurrency, toCurrency);
        try {
            FeignCurrencyClient.FrankfurterResponse response = feignClient.getLatestRates(fromCurrency, toCurrency, apiKey);

            if (response == null || response.rates() == null || !response.rates().containsKey(toCurrency)) {
                throw new CurrencyClientException("Unexpected response from Feign for " + fromCurrency + " -> " + toCurrency);
            }
            return response.rates().get(toCurrency);
        } catch (FeignException e) {
            log.error("Feign API call failed {} -> {}: {}", fromCurrency, toCurrency, e.getMessage());
            throw new CurrencyClientException("Failed to fetch exchange rate (Feign) " + fromCurrency + " -> " + toCurrency, e);
        }
    }

    private BigDecimal fallbackRate(String fromCurrency, String toCurrency, Throwable t) {
        log.warn("Fallback triggered for Feign {} -> {}. Reason: {}", fromCurrency, toCurrency, t.getMessage());
        throw new CurrencyClientException("Currency API is unavailable (Feign Fallback).", t);
    }
}
