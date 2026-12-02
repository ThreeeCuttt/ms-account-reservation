package com.example.currency.client.internal;

import com.example.currency.client.config.CurrencyClientProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.web.client.RestClient;

@Slf4j
public class CurrencyApiHealthIndicator implements HealthIndicator {

    private final RestClient restClient;

    // Кэшируем результат, чтобы не спамить API
    private volatile Health lastHealth = Health.unknown().build();
    private volatile long lastCheckTime = 0;
    private static final long CHECK_INTERVAL_MS = 30_000; // Проверяем раз в 30 секунд

    public CurrencyApiHealthIndicator(CurrencyClientProperties props) {
        this.restClient = RestClient.builder()
                .baseUrl(props.getBaseUrl())
                .build();
    }

    @Override
    public Health health() {
        long now = System.currentTimeMillis();

        // Если прошло больше 30 секунд с последней проверки — проверяем снова
        if (now - lastCheckTime > CHECK_INTERVAL_MS) {
            synchronized (this) {
                if (now - lastCheckTime > CHECK_INTERVAL_MS) {
                    checkApi();
                    lastCheckTime = System.currentTimeMillis();
                }
            }
        }
        return lastHealth;
    }

    private void checkApi() {
        try {
            // Делаем легкий запрос. Frankfurter на /currencies отдает маленький список валют.
            // Это быстро и не тратит "тяжелые" ресурсы.
            restClient.get()
                    .uri("/currencies")
                    .retrieve()
                    .toBodilessEntity();

            lastHealth = Health.up()
                    .withDetail("api", "Currency API is reachable")
                    .build();
        } catch (Exception e) {
            log.warn("Currency API health check failed: {}", e.getMessage());
            lastHealth = Health.down(e)
                    .withDetail("api", "Currency API is unreachable")
                    .build();
        }
    }
}
