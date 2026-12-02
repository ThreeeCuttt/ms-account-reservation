package com.example.currency.client.internal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.Map;

// name - это просто имя бина для Feign. url подставим из настроек в конфигурации.
@FeignClient(name = "frankfurter-client", url = "${app.currency-client.base-url:https://api.frankfurter.app}")
public interface FeignCurrencyClient {

    @GetMapping("/latest")
    FrankfurterResponse getLatestRates(
            @RequestParam("from") String from,
            @RequestParam("to") String to,
            @RequestParam(value = "apikey", required = false) String apiKey
    );

    record FrankfurterResponse(String base, String date, Map<String, BigDecimal> rates) {}
}
