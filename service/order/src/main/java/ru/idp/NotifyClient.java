package ru.idp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class NotifyClient {

    @Autowired
    @Qualifier("notifyRestClient")
    private RestClient notifyRestClient;

    public void send(Long orderId, String message) {
        notifyRestClient.post()
                .uri("/api/notifications")
                .body(new NotifyRequest(orderId, message))
                .retrieve()
                .toBodilessEntity();
    }
}
