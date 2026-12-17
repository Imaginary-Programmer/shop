package ru.idp;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductClient productClient;

    public List<Order> list() {
        return orderRepository.findAll(Sort.by("id"));
    }

    public Order get(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Заказ не был найден"));
    }

    @Transactional
    public Order create(Long productId, Integer quantity) {
        if (productId == null || quantity == null || quantity <= 0)
            throw new IllegalArgumentException("Продукт и его количество обязательно должны быть заполнены");

        ProductDto product = productClient.reserve(productId, quantity);

        Order order = Order.builder()
                .productId(product.id())
                .productName(product.name())
                .quantity(quantity)
                .totalPrice(product.price().multiply(BigDecimal.valueOf(quantity)))
                .status(Status.PROGRESS)
                .createdAt(LocalDateTime.now())
                .build();
        return orderRepository.save(order);
    }
}
