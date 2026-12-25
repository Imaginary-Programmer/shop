package ru.idp.query;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import ru.idp.domain.Order;
import ru.idp.saga.SagaSteps;

import java.sql.Types;

/**
 * Синхронизатор
 */
@Component
public class OrderViewProjector {

    private static final Logger log = LoggerFactory.getLogger(OrderViewProjector.class);

    private static final String UPSERT = """
            insert into orders_view (id, product_id, product_name, quantity, total_price, status, created_at)
            values (:id, :productId, :productName, :quantity, :totalPrice, :status, :createdAt)
            on conflict (id) do update
                set product_name = excluded.product_name,
                    quantity     = excluded.quantity,
                    total_price  = excluded.total_price,
                    status       = excluded.status
            """;

    @Autowired
    @Qualifier("readJdbcClient")
    private JdbcClient readJdbcClient;

    public void project(Order order, String sagaStep) {
        try {
            readJdbcClient.sql(UPSERT)
                    .param("id", order.getId())
                    .param("productId", order.getProductId())
                    .param("productName", order.getProductName(), Types.VARCHAR)
                    .param("quantity", order.getQuantity())
                    .param("totalPrice", order.getTotalPrice(), Types.NUMERIC)
                    .param("status", toViewStatus(sagaStep))
                    .param("createdAt", order.getCreatedAt())
                    .update();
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
