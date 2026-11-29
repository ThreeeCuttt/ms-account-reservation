package com.example.currency.client.config;

import com.example.currency.client.CurrencyService;
import com.example.currency.client.internal.CurrencyServiceImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Автоконфигурация стартера курсов валют.
 * <p>
 * Создаёт бин {@link CurrencyService}, если:
 * <ul>
 *     <li>свойство {@code app.currency-client.enabled} не равно {@code false};</li>
 *     <li>в контексте ещё нет другого бина этого типа.</li>
 * </ul>
 */
@AutoConfiguration
@EnableConfigurationProperties(CurrencyClientProperties.class)
@ConditionalOnProperty(
        prefix = "app.currency-client",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
public class CurrencyClientAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CurrencyService currencyService(CurrencyClientProperties props) {
        return new CurrencyServiceImpl(props);
    }
}