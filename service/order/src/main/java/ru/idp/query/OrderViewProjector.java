package ru.idp.query;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.idp.domain.Order;
import ru.idp.saga.SagaSteps;

/**
 * Синхронизатор
 */
@Component
public class OrderViewProjector {

    private static final Logger log = LoggerFactory.getLogger(OrderViewProjector.class);

    @Autowired
    private OrderViewRepository orderViewRepository;

    public void project(Order order, String sagaStep) {
        try {
            orderViewRepository.save(new OrderView(
                    order.getId(),
                    order.getProductId(),
                    order.getProductName(),
                    order.getQuantity(),
                    order.getTotalPrice(),
                    toViewStatus(sagaStep),
                    order.getCreatedAt()
            ));
        } catch (RuntimeException ex) {
            log.error("Не удалось обновить read-модель по заказу {}: {}", order.getId(), ex.getMessage());
        }
    }

    private String toViewStatus(String step) {
        return switch (step) {
            case SagaSteps.ORDER_CREATED -> "CREATED";
            case SagaSteps.PRODUCT_RESERVED -> "PRODUCT_RESERVED";
            case SagaSteps.NOTIFY_SENT -> "BUYER_NOTIFIED";
            case SagaSteps.PRODUCT_RELEASED, SagaSteps.CANCELLED -> "CANCELLED";
            default -> step;
        };
    }
}
