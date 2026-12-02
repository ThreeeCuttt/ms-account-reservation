package com.example.currency.client.internal;

import com.example.currency.client.CurrencyClientException;
import com.example.currency.client.CurrencyService;
import com.example.currency.client.config.CurrencyClientProperties;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class WebClientCurrencyServiceImpl implements CurrencyService {

    private final WebClient webClient;
    private final String apiKey;

    public WebClientCurrencyServiceImpl(CurrencyClientProperties props, WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl(props.getBaseUrl())
                .build();
        this.apiKey = props.getApiKey();
    }

    @Override
    @Retry(name = "currencyClient")
    @CircuitBreaker(name = "currencyClient", fallbackMethod = "fallbackRate")
    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        log.debug("WebClient: requesting exchange rate from {} to {}", fromCurrency, toCurrency);
        try {
            FrankfurterResponse response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/latest")
                            .queryParam("from", fromCurrency)
                            .queryParam("to", toCurrency)
                            .queryParamIfPresent("apikey", Optional.ofNullable(apiKey).filter(k -> !k.isBlank()))
                            .build())
                    .retrieve()
                    .bodyToMono(FrankfurterResponse.class)
                    .block(Duration.ofMillis(3000));

            if (response == null || response.rates() == null || !response.rates().containsKey(toCurrency)) {
                throw new CurrencyClientException("Unexpected response from WebClient for " + fromCurrency + " -> " + toCurrency);
            }
            return response.rates().get(toCurrency);
        } catch (WebClientException e) {
            log.error("WebClient API call failed {} -> {}: {}", fromCurrency, toCurrency, e.getMessage());
            throw new CurrencyClientException("Failed to fetch exchange rate (WebClient) " + fromCurrency + " -> " + toCurrency, e);
        }
    }

    private BigDecimal fallbackRate(String fromCurrency, String toCurrency, Throwable t) {
        log.warn("Fallback triggered for WebClient {} -> {}. Reason: {}", fromCurrency, toCurrency, t.getMessage());
        throw new CurrencyClientException("Currency API is unavailable (WebClient Fallback).", t);
    }

    record FrankfurterResponse(String base, String date, Map<String, BigDecimal> rates) {}
}
