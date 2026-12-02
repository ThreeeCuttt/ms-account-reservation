package com.example.currency.client;

/**
 * Исключение, выбрасываемое клиентом курсов валют при сетевых ошибках,
 * таймаутах или некорректном ответе внешнего API.
 * <p>
 * Наследуется от {@link RuntimeException}, чтобы не заставлять потребителей
 * стартера оборачивать каждый вызов в {@code try-catch}.
 */
public class CurrencyClientException extends RuntimeException {

    public CurrencyClientException(String message) {
        super(message);
    }

    public CurrencyClientException(String message, Throwable cause) {
        super(message, cause);
    }
}
