package ru.idp.query;

import ru.idp.saga.SagaLog;
import ru.idp.saga.SagaLogRepository;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrderQueryService {

    @Autowired
    private OrderQueryRepository orderQueryRepository;

    @Autowired
    private SagaLogRepository sagaLogRepository;

    public List<OrderView> list() {
        return orderQueryRepository.findAllViews();
    }

    public OrderView get(Long id) {
        return orderQueryRepository
                .findViewById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заказ не был найден"));
    }

    public List<SagaLog> sagaLog(Long orderId) {
        return sagaLogRepository.findByOrderIdOrderByCreatedAtAscIdAsc(orderId);
    }
}
