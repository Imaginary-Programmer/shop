package ru.idp;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderSagaOrchestrator sagaOrchestrator;

    public List<Order> list() {
        return orderRepository.findAll(Sort.by("id"));
    }

    public Order get(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Заказ не был найден"));
    }

    public Order create(CreateOrderRequest request) {
        if (request.productId() == null || request.quantity() == null || request.quantity() <= 0)
            throw new IllegalArgumentException("Продукт и его количество обязательно должны быть заполнены");

        return sagaOrchestrator.createOrder(request);
    }
}
