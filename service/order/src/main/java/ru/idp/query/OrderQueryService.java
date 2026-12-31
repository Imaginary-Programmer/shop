package ru.idp.query;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderQueryService {

    @Autowired
    private OrderViewRepository orderViewRepository;

    public List<OrderView> list() {
        return orderViewRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public OrderView get(Long id) {
        return orderViewRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заказ не был найден"));
    }
}
