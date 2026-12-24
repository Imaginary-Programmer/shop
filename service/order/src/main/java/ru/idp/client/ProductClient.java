package ru.idp.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import ru.idp.exception.ProductUnavailableException;

@Component
public class ProductClient {

    @Autowired
    @Qualifier("productRestClient")
    private RestClient productRestClient;

    @CircuitBreaker(name = "product", fallbackMethod = "reserveFallback")
    public ProductDto reserve(Long productId, int quantity) {
        return productRestClient.post()
                .uri("/api/products/{id}/reserve?quantity={quantity}", productId, quantity)
                .retrieve()
                .body(ProductDto.class);
    }

    @CircuitBreaker(name = "product", fallbackMethod = "releaseFallback")
    public void release(Long productId, int quantity) {
        productRestClient.post()
                .uri("/api/products/{id}/release?quantity={quantity}", productId, quantity)
                .retrieve()
                .toBodilessEntity();
    }

    private ProductDto reserveFallback(Long productId, int quantity, Throwable ex) {
        if (ex instanceof HttpClientErrorException clientError)
            throw clientError;
        throw new ProductUnavailableException("Каталог временно недоступен, попробуйте позже", ex);
    }

    private void releaseFallback(Long productId, int quantity, Throwable ex) {
        if (ex instanceof HttpClientErrorException clientError)
            throw clientError;
        throw new ProductUnavailableException("Каталог временно недоступен, попробуйте позже", ex);
    }
}
