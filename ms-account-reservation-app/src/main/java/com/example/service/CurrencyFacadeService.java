package com.example.service;

import com.example.currency.client.CurrencyClientException;
import com.example.currency.client.CurrencyService;
import com.example.service.exception.CurrencyRateUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyFacadeService {

    private final CurrencyService currencyService;

    public BigDecimal getRate(String fromCurrency, String toCurrency) {
        try {
            return currencyService.getExchangeRate(fromCurrency, toCurrency);
        } catch (CurrencyClientException e) {
            log.error("Не удалось получить курс {} -> {}: {}", fromCurrency, toCurrency, e.getMessage());
            throw new CurrencyRateUnavailableException(
                    String.format("Курс %s -> %s временно недоступен", fromCurrency, toCurrency), e);
        }
    }
}
