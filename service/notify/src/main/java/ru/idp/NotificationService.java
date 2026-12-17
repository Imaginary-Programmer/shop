package ru.idp;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public List<Notification> list() {
        return notificationRepository.findAll(Sort.by("id"));
    }

    public Notification get(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Уведомление не было найдено"));
    }

    public Notification create(CreateNotificationRequest request) {
        if (request.orderId() == null || request.message() == null || request.message().isBlank()) {
            throw new IllegalArgumentException("Номер заказа и сообщение обязательны");
        }

        Notification notification = Notification.builder()
                .orderId(request.orderId())
                .message(request.message())
                .createdAt(LocalDateTime.now())
                .build();
        return notificationRepository.save(notification);
    }
}
