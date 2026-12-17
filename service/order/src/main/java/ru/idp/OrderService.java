package ru.idp;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private static final Logger log =  LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductClient productClient;

    @Autowired
    private NotifyClient notifyClient;

    public List<Order> list() {
        return orderRepository.findAll(Sort.by("id"));
    }

    public Order get(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Заказ не был найден"));
    }

    @Transactional
    public Order create(CreateOrderRequest request) {
        if (request.productId() == null || request.quantity() == null || request.quantity() <= 0)
            throw new IllegalArgumentException("Продукт и его количество обязательно должны быть заполнены");

        ProductDto product = productClient.reserve(request.productId(), request.quantity());

        Order order = Order.builder()
                .productId(product.id())
                .productName(product.name())
                .quantity(request.quantity())
                .totalPrice(product.price().multiply(BigDecimal.valueOf(request.quantity())))
                .status(Status.PRODUCT_RESERVED)
                .createdAt(LocalDateTime.now())
                .build();
        Order saved = orderRepository.save(order);

        try {
            notifyClient.send(saved.getId(), "Заказ " + saved.getId() + " создан");
            saved.setStatus(Status.BUYER_NOTIFIED);
        } catch (Exception ex) {
            log.warn("Не удалось отправить уведомление по заказу {}: {}", saved.getId(), ex.getMessage());
        }

        return saved;
    }
}
