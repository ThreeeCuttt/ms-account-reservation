package com.example.service;

import com.example.currency.client.CurrencyClientException;
import com.example.currency.client.CurrencyService;
import com.example.service.exception.CurrencyRateUnavailableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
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
    private CurrencyService currencyService;

    @InjectMocks
    private CurrencyFacadeService currencyFacadeService;

    @Test
    void shouldDelegateToCurrencyServiceAndReturnRate() {
        when(currencyService.getExchangeRate("USD", "EUR"))
                .thenReturn(new BigDecimal("0.92"));

        BigDecimal result = currencyFacadeService.getRate("USD", "EUR");

        assertThat(result).isEqualByComparingTo("0.92");
    }

    @Test
    void shouldWrapCurrencyClientExceptionIntoBusinessException() {
        when(currencyService.getExchangeRate("USD", "EUR"))
                .thenThrow(new CurrencyClientException("Сеть упала"));

        assertThatThrownBy(() -> currencyFacadeService.getRate("USD", "EUR"))
                .isInstanceOf(CurrencyRateUnavailableException.class)
                .hasMessageContaining("временно недоступен")
                .hasCauseInstanceOf(CurrencyClientException.class);
    }

    @Test
    void shouldWrapCircuitBreakerExceptionIntoBusinessException() {
        // Создаем настоящий CircuitBreaker с настройками по умолчанию
        CircuitBreaker circuitBreaker = CircuitBreaker.ofDefaults("test");
        // Генерируем правильное исключение Resilience4j
        CallNotPermittedException exception = CallNotPermittedException.createCallNotPermittedException(circuitBreaker);

        when(currencyService.getExchangeRate("USD", "EUR"))
                .thenThrow(exception);

        assertThatThrownBy(() -> currencyFacadeService.getRate("USD", "EUR"))
                .isInstanceOf(CurrencyRateUnavailableException.class)
                .hasMessageContaining("временно недоступен")
                .hasCauseInstanceOf(CallNotPermittedException.class);
    }
}
