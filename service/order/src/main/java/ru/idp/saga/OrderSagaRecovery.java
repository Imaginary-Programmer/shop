package ru.idp.saga;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import ru.idp.domain.Order;
import ru.idp.domain.OrderRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OrderSagaRecovery {

    private static final Logger log = LoggerFactory.getLogger(OrderSagaRecovery.class);

    @Autowired
    private SagaLogRepository sagaLogRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderSagaOrchestrator orchestrator;

    @Value("${saga.recovery.min-age-seconds:15}")
    private long minAgeSeconds;

    @SchedulerLock(name = "orderSagaRecovery", lockAtMostFor = "5m")
    @EventListener(ApplicationReadyEvent.class)
    public void recoverOnStartup() {
        log.info("Восстановление незавершённых саг...");
        recover();
    }

    @SchedulerLock(name = "orderSagaRecovery", lockAtMostFor = "5m")
    @Scheduled(fixedDelayString = "${saga.recovery.delay:10000}",
               initialDelayString = "${saga.recovery.delay:10000}")
    public void recoverScheduled() {
        recover();
    }

    public void recover() {
        LocalDateTime before = LocalDateTime.now().minusSeconds(minAgeSeconds);
        List<SagaLog> incomplete = sagaLogRepository.findIncomplete(before);
        for (SagaLog entry : incomplete) {
            Order order = orderRepository.findById(entry.getOrderId()).orElse(null);
            if (order == null) {
                log.warn("Заказ {} из saga_log не найден, пропускаем", entry.getOrderId());
                continue;
            }
            try {
                orchestrator.advance(order, entry.getStep());
                log.info("Сага по заказу {} продолжена с шага {}", entry.getOrderId(), entry.getStep());
            } catch (RuntimeException ex) {
                log.warn("Сагу по заказу {} пока не удалось завершить: {}",
                        entry.getOrderId(), ex.getMessage());
            }
        }
    }
}
