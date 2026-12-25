package ru.idp.query;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderView(
        Long id,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal totalPrice,
        String status,
        LocalDateTime createdAt
) {
}
