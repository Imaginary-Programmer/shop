package ru.idp.saga;

import ru.idp.client.NotifyClient;
import ru.idp.client.ProductClient;
import ru.idp.client.ProductDto;
import ru.idp.command.CreateOrderRequest;
import ru.idp.domain.Order;
import ru.idp.domain.OrderRepository;
import ru.idp.exception.NotifyFailedException;
import ru.idp.query.OrderViewProjector;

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
    private SagaLogRepository sagaLogRepository;

    @Autowired
    private OrderViewProjector orderViewProjector;

    @Autowired
    private ProductClient productClient;

    @Autowired
    private NotifyClient notifyClient;

    public Order createOrder(CreateOrderRequest request) {
        Order order = orderRepository.save(Order.builder()
                .productId(request.productId())
                .quantity(request.quantity())
                .createdAt(LocalDateTime.now())
                .build());

        logStep(order, SagaSteps.ORDER_CREATED);
        advance(order, SagaSteps.ORDER_CREATED);
        return order;
    }

    public void advance(Order order, String step) {
        // Резерв товара
        if (SagaSteps.ORDER_CREATED.equals(step)) {
            try {
                ProductDto product = productClient.reserve(order.getProductId(), order.getQuantity());
                order.setProductName(product.name());
                order.setTotalPrice(product.price().multiply(BigDecimal.valueOf(order.getQuantity())));
                orderRepository.save(order);

                logStep(order, SagaSteps.PRODUCT_RESERVED);
                step = SagaSteps.PRODUCT_RESERVED;
            } catch (RuntimeException ex) {
                log.warn("Не удалось зарезервировать товар по заказу {}. Отмена заказа: {}",
                        order.getId(), ex.getMessage());
                logStep(order, SagaSteps.CANCELLED);
                throw ex;
            }
        }

        // Уведомление
        if (SagaSteps.PRODUCT_RESERVED.equals(step)) {
            try {
                notifyClient.send(order.getId(), "Заказ " + order.getId() + " создан");
                logStep(order, SagaSteps.NOTIFY_SENT);
            } catch (RuntimeException ex) {
                log.warn("Уведомление по заказу {} не отправлено. Запуск компенсации: {}",
                        order.getId(), ex.getMessage());

                try {
                    productClient.release(order.getProductId(), order.getQuantity());
                } catch (RuntimeException releaseEx) {
                    log.warn("Не удалось вернуть товар по заказу {} ({}), повторим позже",
                            order.getId(), releaseEx.getMessage());
                    throw new NotifyFailedException("Сервис уведомлений недоступен, заказ отменён");
                }

                logStep(order, SagaSteps.PRODUCT_RELEASED);
                logStep(order, SagaSteps.CANCELLED);
                throw new NotifyFailedException("Сервис уведомлений недоступен, заказ отменён");
            }
        } else if (SagaSteps.PRODUCT_RELEASED.equals(step)) {
            logStep(order, SagaSteps.CANCELLED);
        }
    }

    private void logStep(Order order, String step) {
        sagaLogRepository.save(SagaLog.builder()
                .orderId(order.getId())
                .step(step)
                .createdAt(LocalDateTime.now())
                .build());
        orderViewProjector.project(order, step);
    }
}
