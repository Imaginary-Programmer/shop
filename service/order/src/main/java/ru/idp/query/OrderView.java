package ru.idp.query;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "orders_view")
public record OrderView(
        @Id Long id,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal totalPrice,
        String status,
        LocalDateTime createdAt
) {
}
