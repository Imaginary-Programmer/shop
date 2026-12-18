package ru.idp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderView(
        Long id,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal totalPrice,
        Status status,
        LocalDateTime createdAt
) {
}
