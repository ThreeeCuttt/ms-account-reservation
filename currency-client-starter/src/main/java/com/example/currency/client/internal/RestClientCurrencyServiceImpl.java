package com.example.currency.client.internal;

import com.example.currency.client.CurrencyClientException;
import com.example.currency.client.CurrencyService;
import com.example.currency.client.config.CurrencyClientProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

/**
 * Реализация {@link CurrencyService} через {@link RestClient} и публичное API frankfurter.app.
 */
@Slf4j
public class RestClientCurrencyServiceImpl implements CurrencyService {

    private final RestClient restClient;
    private final String apiKey;

    /**
     * Боевой конструктор. Создаёт RestClient с настроенными таймаутами.
     */
    public RestClientCurrencyServiceImpl(CurrencyClientProperties props) {
        // Настраиваем таймауты через стандартный JDK HttpClient (без лишних зависимостей)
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

    /**
     * Конструктор для тестов (package-private). Позволяет подсунуть MockRestServiceServer.
     */
    RestClientCurrencyServiceImpl(CurrencyClientProperties props, RestClient restClient) {
        this.restClient = restClient;
        this.apiKey = props.getApiKey();
    }

    @Override
    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        log.debug("Requesting exchange rate from {} to {}", fromCurrency, toCurrency);

        try {
            // Делаем GET запрос к API: /latest?from=USD&to=EUR
            FrankfurterResponse response = restClient.get()
                    .uri(uri -> uri
                            .path("/latest")
                            .queryParam("from", fromCurrency)
                            .queryParam("to", toCurrency)
                            // Добавляем apiKey, только если он есть и не пустой
                            .queryParamIfPresent("apikey",
                                    Optional.ofNullable(apiKey).filter(k -> !k.isBlank()))
                            .build())
                    .retrieve()
                    .body(FrankfurterResponse.class);

            // Проверяем, что ответ не пустой и в нём есть нужная валюта
            if (response == null || response.rates() == null || !response.rates().containsKey(toCurrency)) {
                throw new CurrencyClientException(
                        "Unexpected response from currency API for " + fromCurrency + " -> " + toCurrency);
            }

            return response.rates().get(toCurrency);

        } catch (RestClientException e) {
            // Ловим сетевые ошибки (таймаут, 500 ошибка и т.д.) и оборачиваем в наше исключение
            log.error("Currency API call failed {} -> {}: {}", fromCurrency, toCurrency, e.getMessage());
            throw new CurrencyClientException(
                    "Failed to fetch exchange rate " + fromCurrency + " -> " + toCurrency, e);
        }
    }

    /**
     * Внутренний record (Java 21) для парсинга JSON-ответа от frankfurter.app.
     * Пример ответа: {"amount":1.0,"base":"USD","date":"2024-01-01","rates":{"EUR":0.92}}
     */
    record FrankfurterResponse(String base, String date, Map<String, BigDecimal> rates) {
    }
}
