package ru.idp.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.idp.saga.SagaLog;
import ru.idp.saga.SagaLogRepository;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class SagaLogController {

    @Autowired
    private SagaLogRepository sagaLogRepository;

    @GetMapping("/{id}/saga-log")
    public ResponseEntity<List<SagaLog>> sagaLog(@PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(sagaLogRepository.findByOrderIdOrderByCreatedAtAscIdAsc(id));
    }
}
