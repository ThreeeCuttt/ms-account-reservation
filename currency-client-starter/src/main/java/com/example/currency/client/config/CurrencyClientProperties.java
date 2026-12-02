package com.example.currency.client.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Настройки клиента курсов валют.
 * <p>
 * Привязываются к секции {@code app.currency-client.*} в application.yml.
 * Например, {@code app.currency-client.base-url: https://api.frankfurter.app}
 * автоматически попадёт в поле {@code baseUrl}.
 */
@Data
@ConfigurationProperties(prefix = "app.currency-client")
public class CurrencyClientProperties {

    /**
     * Включён ли стартер. Если false — бин CurrencyService не создаётся.
     */
    private boolean enabled = true;

    private String clientType = "rest";

    /**
     * Базовый URL публичного API (например, https://api.frankfurter.app).
     */
    private String baseUrl = "https://api.frankfurter.app";

    /**
     * Опциональный API-ключ. Добавляется к запросу, если не пустой.
     */
    private String apiKey;

    /**
     * Таймаут установки соединения в миллисекундах.
     */
    private int connectTimeout = 3000;

    /**
     * Таймаут ожидания ответа в миллисекундах.
     */
    private int readTimeout = 3000;
}
