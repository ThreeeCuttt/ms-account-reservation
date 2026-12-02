package com.example.currency.client.config;

import com.example.currency.client.internal.CurrencyApiHealthIndicator;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(HealthIndicator.class) // Работает только если в проекте есть Actuator
@ConditionalOnProperty(
        prefix = "app.currency-client",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
public class CurrencyClientHealthConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "currencyApiHealthIndicator")
    public HealthIndicator currencyApiHealthIndicator(CurrencyClientProperties props) {
        return new CurrencyApiHealthIndicator(props);
    }
}
