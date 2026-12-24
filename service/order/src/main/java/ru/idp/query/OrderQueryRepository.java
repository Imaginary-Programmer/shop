package ru.idp.query;

import ru.idp.domain.Order;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderQueryRepository extends Repository<Order, Long> {

    @Query("""
           select new ru.idp.query.OrderView(o.id, o.productId, o.productName, o.quantity,
                                       o.totalPrice, o.createdAt)
           from Order o
           order by o.id
           """)
    List<OrderView> findAllViews();

    @Query("""
           select new ru.idp.query.OrderView(o.id, o.productId, o.productName, o.quantity,
                                       o.totalPrice, o.createdAt)
           from Order o
           where o.id = :id
           """)
    Optional<OrderView> findViewById(@Param("id") Long id);
}
