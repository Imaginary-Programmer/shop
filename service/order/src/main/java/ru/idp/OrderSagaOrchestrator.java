package ru.idp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class OrderSagaOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(OrderSagaOrchestrator.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductClient productClient;

    @Autowired
    private NotifyClient notifyClient;

    public Order createOrder(CreateOrderRequest request) {
        Order order = orderRepository.save(Order.builder()
                .productId(request.productId())
                .quantity(request.quantity())
                .status(Status.CREATED)
                .createdAt(LocalDateTime.now())
                .build());

        ProductDto product;
        try {
            product = productClient.reserve(request.productId(), request.quantity());
        } catch (RuntimeException reserveException) {
            log.warn("Не удалось зарезервировать товар по заказу {}, отменяю заказ: {}",
                    order.getId(), reserveException.getMessage());
            order.setStatus(Status.CANCELLED);
            orderRepository.save(order);
            throw reserveException;
        }

        order.setProductName(product.name());
        order.setTotalPrice(product.price().multiply(BigDecimal.valueOf(request.quantity())));
        order.setStatus(Status.PRODUCT_RESERVED);
        orderRepository.save(order);

        try {
            notifyClient.send(order.getId(), "Заказ " + order.getId() + " создан");
        } catch (RuntimeException notifySendException) {
            log.warn("Уведомление по заказу {} не отправлено, откат саги: {}",
                    order.getId(), notifySendException.getMessage());
            try {
                productClient.release(order.getProductId(), order.getQuantity());
            } catch (RuntimeException releaseException) {
                log.error("Не удалось вернуть товар на склад по заказу {}: {}",
                        order.getId(), releaseException.getMessage());
            }
            order.setStatus(Status.CANCELLED);
            orderRepository.save(order);
            throw new NotifyFailedException("Сервис уведомлений недоступен, заказ отменён");
        }

        order.setStatus(Status.BUYER_NOTIFIED);
        return orderRepository.save(order);
    }
}
