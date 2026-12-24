package ru.idp.query;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Read-модель заказа (CQRS, сторона чтения). */
public record OrderView(
        Long id,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal totalPrice,
        LocalDateTime createdAt
) {
}
