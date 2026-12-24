package ru.idp.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import ru.idp.exception.NotifyUnavailableException;

@Component
public class NotifyClient {

    @Autowired
    @Qualifier("notifyRestClient")
    private RestClient notifyRestClient;

    @CircuitBreaker(name = "notify", fallbackMethod = "sendFallback")
    public void send(Long orderId, String message) {
        notifyRestClient.post()
                .uri("/api/notifications")
                .body(new NotifyRequest(orderId, message))
                .retrieve()
                .toBodilessEntity();
    }

    private void sendFallback(Long orderId, String message, Throwable ex) {
        if (ex instanceof HttpClientErrorException clientError)
            throw clientError;
        throw new NotifyUnavailableException("Сервис уведомлений временно недоступен", ex);
    }
}
