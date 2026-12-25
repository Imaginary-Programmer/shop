package ru.idp.query;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderQueryService {

    private static final String SELECT_VIEW =
            "select id, product_id, product_name, quantity, total_price, status, created_at from orders_view";

    @Autowired
    @Qualifier("readJdbcClient")
    private JdbcClient readJdbcClient;

    public List<OrderView> list() {
        return readJdbcClient.sql(SELECT_VIEW + " order by id")
                .query(OrderView.class)
                .list();
    }

    public OrderView get(Long id) {
        return readJdbcClient.sql(SELECT_VIEW + " where id = :id")
                .param("id", id)
                .query(OrderView.class)
                .optional()
                .orElseThrow(() -> new EntityNotFoundException("Заказ не был найден"));
    }
}
