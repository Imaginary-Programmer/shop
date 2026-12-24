package ru.idp.command;

public record CreateOrderRequest(Long productId, Integer quantity) {
}
