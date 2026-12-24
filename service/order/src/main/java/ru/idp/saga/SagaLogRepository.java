package ru.idp.saga;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface SagaLogRepository extends JpaRepository<SagaLog, Long> {

    List<SagaLog> findByOrderIdOrderByCreatedAtAscIdAsc(Long orderId);

    @Query("""
           select l from SagaLog l
           where l.createdAt < :before
             and l.createdAt = (select max(l2.createdAt) from SagaLog l2 where l2.orderId = l.orderId)
             and l.step not in ('NOTIFY_SENT', 'CANCELLED')
           """)
    List<SagaLog> findIncomplete(@Param("before") LocalDateTime before);
}
