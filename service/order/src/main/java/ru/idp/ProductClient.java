package ru.idp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ProductClient {

    @Autowired
    @Qualifier("productRestClient")
    private RestClient productRestClient;

    public ProductDto reserve(Long productId, int quantity) {
        return productRestClient.post()
                .uri("/api/products/{id}/reserve?quantity={quantity}", productId, quantity)
                .retrieve()
                .body(ProductDto.class);
    }

    public void release(Long productId, int quantity) {
        productRestClient.post()
                .uri("/api/products/{id}/release?quantity={quantity}", productId, quantity)
                .retrieve()
                .toBodilessEntity();
    }
}
