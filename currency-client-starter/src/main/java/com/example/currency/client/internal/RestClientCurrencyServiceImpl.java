package com.example.currency.client.internal;

import com.example.currency.client.CurrencyClientException;
import com.example.currency.client.CurrencyService;
import com.example.currency.client.config.CurrencyClientProperties;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class RestClientCurrencyServiceImpl implements CurrencyService {

    private final RestClient restClient;
    private final String apiKey;

    public RestClientCurrencyServiceImpl(CurrencyClientProperties props) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(props.getConnectTimeout()))
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(props.getReadTimeout()));

        this.restClient = RestClient.builder()
                .baseUrl(props.getBaseUrl())
                .requestFactory(requestFactory)
                .build();
        this.apiKey = props.getApiKey();
    }

    public RestClientCurrencyServiceImpl(CurrencyClientProperties props, RestClient restClient) {
        this.restClient = restClient;
        this.apiKey = props.getApiKey();
    }

    @Override
    @Retry(name = "currencyClient")
    @CircuitBreaker(name = "currencyClient", fallbackMethod = "fallbackRate")
    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        log.debug("RestClient: requesting exchange rate from {} to {}", fromCurrency, toCurrency);

        try {
            FrankfurterResponse response = restClient.get()
                    .uri(uri -> uri
                            .path("/latest")
                            .queryParam("from", fromCurrency)
                            .queryParam("to", toCurrency)
                            .queryParamIfPresent("apikey",
                                    Optional.ofNullable(apiKey).filter(k -> !k.isBlank()))
                            .build())
                    .retrieve()
                    .body(FrankfurterResponse.class);

            if (response == null || response.rates() == null || !response.rates().containsKey(toCurrency)) {
                throw new CurrencyClientException("Unexpected response from RestClient for " + fromCurrency + " -> " + toCurrency);
            }
            return response.rates().get(toCurrency);
        } catch (RestClientException e) {
            log.error("RestClient API call failed {} -> {}: {}", fromCurrency, toCurrency, e.getMessage());
            throw new CurrencyClientException("Failed to fetch exchange rate (RestClient) " + fromCurrency + " -> " + toCurrency, e);
        }
    }

    private BigDecimal fallbackRate(String fromCurrency, String toCurrency, Throwable t) {
        log.warn("Fallback triggered for RestClient {} -> {}. Reason: {}", fromCurrency, toCurrency, t.getMessage());
        throw new CurrencyClientException("Currency API is unavailable (RestClient Fallback).", t);
    }

    record FrankfurterResponse(String base, String date, Map<String, BigDecimal> rates) {
    }
}

