package ru.idp.command;

import ru.idp.domain.Order;
import ru.idp.saga.OrderSagaOrchestrator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderCommandService {

    @Autowired
    private OrderSagaOrchestrator sagaOrchestrator;

    public Order create(CreateOrderRequest request) {
        if (request.productId() == null || request.quantity() == null || request.quantity() <= 0)
            throw new IllegalArgumentException("Продукт и его количество обязательно должны быть заполнены");

        return sagaOrchestrator.createOrder(request);
    }
}
