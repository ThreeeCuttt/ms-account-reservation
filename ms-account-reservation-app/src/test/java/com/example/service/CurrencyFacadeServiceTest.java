package com.example.service;

import com.example.currency.client.CurrencyClientException;
import com.example.currency.client.CurrencyService;
import com.example.service.exception.CurrencyRateUnavailableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrencyFacadeServiceTest {

    @Mock
    private CurrencyService currencyService; // Робот-курьер

    @InjectMocks
    private CurrencyFacadeService currencyFacadeService; // Секретарь (тестируем его)

    @Test
    void shouldDelegateToCurrencyServiceAndReturnRate() {
        // 1. Учим робота-курьера: "Если тебя попросят USD -> EUR, верни 0.92"
        when(currencyService.getExchangeRate("USD", "EUR"))
                .thenReturn(new BigDecimal("0.92"));

        // 2. Секретарь получает запрос и зовет робота
        BigDecimal result = currencyFacadeService.getRate("USD", "EUR");

        // 3. Проверяем, что Секретарь вернул правильный ответ
        assertThat(result).isEqualByComparingTo("0.92");
    }

    @Test
    void shouldWrapCurrencyClientExceptionIntoBusinessException() {
        // 1. Учим робота-курьера: "Если тебя попросят USD -> EUR, сломайся"
        when(currencyService.getExchangeRate("USD", "EUR"))
                .thenThrow(new CurrencyClientException("Сеть упала"));

        // 2. Проверяем, что Секретарь не пропустит грязную ошибку наружу,
        // а поймает её и выкинет красивую бизнес-ошибку
        assertThatThrownBy(() -> currencyFacadeService.getRate("USD", "EUR"))
                .isInstanceOf(CurrencyRateUnavailableException.class)
                .hasMessageContaining("временно недоступен")
                .hasCauseInstanceOf(CurrencyClientException.class); // проверяем, что причина сохранена
    }
}
