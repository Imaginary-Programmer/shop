package ru.idp;

public record CreateNotificationRequest(Long orderId, String message) {
}
