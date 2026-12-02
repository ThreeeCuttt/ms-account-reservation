package com.example.currency.client.internal;

import com.example.currency.client.CurrencyClientException;
import com.example.currency.client.config.CurrencyClientProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class RestClientCurrencyServiceImplTest {

    private MockRestServiceServer mockServer;
    private RestClientCurrencyServiceImpl currencyService;

    @BeforeEach
    void setUp() {
        // 1. Создаем "симулятор дороги" на базе RestClient.Builder
        RestClient.Builder builder = RestClient.builder().baseUrl("https://api.frankfurter.app");
        mockServer = MockRestServiceServer.bindTo(builder).build();

        CurrencyClientProperties props = new CurrencyClientProperties();
        props.setBaseUrl("https://api.frankfurter.app");

        // 2. Используем тот самый package-private конструктор для тестов!
        currencyService = new RestClientCurrencyServiceImpl(props, builder.build());
    }

    @Test
    void shouldReturnRateOnSuccess() {
        // Даем симулятору инструкцию: "Ожидай запрос на такой-то URL и верни этот JSON"
        mockServer.expect(requestTo("https://api.frankfurter.app/latest?from=USD&to=EUR"))
                .andRespond(withSuccess(
                        "{\"amount\":1.0,\"base\":\"USD\",\"date\":\"2024-01-01\",\"rates\":{\"EUR\":0.92}}",
                        MediaType.APPLICATION_JSON));

        // Вызываем наш метод
        BigDecimal rate = currencyService.getExchangeRate("USD", "EUR");

        // Проверяем, что курьер достал правильную цифру
        assertThat(rate).isEqualByComparingTo("0.92");

        // Проверяем, что запрос реально был отправлен (симулятор не обманули)
        mockServer.verify();
    }

    @Test
    void shouldThrowExceptionOnHttpError() {
        // Даем инструкцию: "Если будет запрос, ответь ошибкой 500"
        mockServer.expect(requestTo("https://api.frankfurter.app/latest?from=USD&to=EUR"))
                .andRespond(withServerError());

        // Проверяем, что наш курьер не падает с грязной ошибкой Spring, а кидает НАШУ обертку
        assertThatThrownBy(() -> currencyService.getExchangeRate("USD", "EUR"))
                .isInstanceOf(CurrencyClientException.class)
                .hasMessageContaining("Failed to fetch exchange rate (RestClient) USD -> EUR");
    }
}
