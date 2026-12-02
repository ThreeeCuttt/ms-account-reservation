package com.example.currency.client;

import java.math.BigDecimal;

/**
 * Клиент для получения курсов валют.
 * <p>
 * Реализация по умолчанию ({@code CurrencyServiceImpl}) ходит в публичное API frankfurter.app.
 * Бин создаётся автоконфигурацией {@code CurrencyClientAutoConfiguration},
 * если в контексте нет другого бина этого типа.
 */
public interface CurrencyService {

    /**
     * Возвращает курс обмена из {@code fromCurrency} в {@code toCurrency}.
     *
     * @param fromCurrency код исходной валюты (например, "USD")
     * @param toCurrency   код целевой валюты (например, "EUR")
     * @return курс обмена (например, 0.92 для USD→EUR)
     * @throws CurrencyClientException при ошибках HTTP, таймаутах или некорректном ответе API
     */
    BigDecimal getExchangeRate(String fromCurrency, String toCurrency);
}
