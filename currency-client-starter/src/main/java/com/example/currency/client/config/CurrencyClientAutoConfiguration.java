package com.example.currency.client.config;

import com.example.currency.client.CurrencyService;
import com.example.currency.client.internal.FeignCurrencyClient;
import com.example.currency.client.internal.FeignCurrencyServiceImpl;
import com.example.currency.client.internal.RestClientCurrencyServiceImpl;
import com.example.currency.client.internal.WebClientCurrencyServiceImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@AutoConfiguration
@EnableConfigurationProperties(CurrencyClientProperties.class)
@ConditionalOnProperty(
        prefix = "app.currency-client",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
public class CurrencyClientAutoConfiguration {

    /**
     * Стратегия 1: RestClient (по умолчанию, если client-type не указан или равен "rest").
     */
    @Bean
    @ConditionalOnMissingBean(CurrencyService.class)
    @ConditionalOnProperty(
            prefix = "app.currency-client",
            name = "client-type",
            havingValue = "rest",
            matchIfMissing = true)
    public CurrencyService restClientCurrencyService(CurrencyClientProperties props) {
        return new RestClientCurrencyServiceImpl(props);
    }

    /**
     * Стратегия 2: WebClient (если client-type=webclient).
     */
    @Bean
    @ConditionalOnMissingBean(CurrencyService.class)
    @ConditionalOnProperty(
            prefix = "app.currency-client",
            name = "client-type",
            havingValue = "webclient")
    public CurrencyService webClientCurrencyService(CurrencyClientProperties props, WebClient.Builder webClientBuilder) {
        return new WebClientCurrencyServiceImpl(props, webClientBuilder);
    }

    /**
     * Стратегия 3: OpenFeign (если client-type=feign).
     * Feign требует отдельной конфигурации с @EnableFeignClients.
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(
            prefix = "app.currency-client",
            name = "client-type",
            havingValue = "feign")
    @EnableFeignClients(clients = FeignCurrencyClient.class)
    static class FeignConfiguration {

        @Bean
        @ConditionalOnMissingBean(CurrencyService.class)
        public CurrencyService feignCurrencyService(FeignCurrencyClient feignClient, CurrencyClientProperties props) {
            return new FeignCurrencyServiceImpl(feignClient, props);
        }
    }
}