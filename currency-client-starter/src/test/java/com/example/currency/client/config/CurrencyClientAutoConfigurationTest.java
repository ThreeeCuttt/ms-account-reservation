package com.example.currency.client.config;

import com.example.currency.client.CurrencyService;
import com.example.currency.client.internal.RestClientCurrencyServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CurrencyClientAutoConfigurationTest {

    // Создаём "мини-Spring", который знает только про нашу автоконфигурацию
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CurrencyClientAutoConfiguration.class));

    @Test
    void shouldCreateBeanByDefault() {
        runner.run(context -> {
            // Проверяем: бин создался и он правильного типа
            assertThat(context).hasSingleBean(CurrencyService.class);
            assertThat(context.getBean(CurrencyService.class)).isInstanceOf(RestClientCurrencyServiceImpl.class);
        });
    }

    @Test
    void shouldNotCreateBeanWhenDisabled() {
        runner.withPropertyValues("app.currency-client.enabled=false")
                .run(context -> {
                    // Проверяем: если выключили в настройках, бина НЕТ
                    assertThat(context).doesNotHaveBean(CurrencyService.class);
                });
    }

    @Test
    void shouldNotCreateBeanIfUserAlreadyHasOne() {
        runner.withBean("customCurrencyService", CurrencyService.class,
                        () -> (from, to) -> BigDecimal.ONE)
                .run(context -> {
                    // Проверяем: если пользователь сам создал бин, наш не перезаписывает его
                    assertThat(context).hasSingleBean(CurrencyService.class);
                    assertThat(context.getBean(CurrencyService.class)).isNotInstanceOf(RestClientCurrencyServiceImpl.class);
                });
    }
}
