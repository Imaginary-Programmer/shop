package ru.idp.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.idp.query.OrderQueryService;
import ru.idp.query.OrderView;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderQueryController {

    @Autowired
    private OrderQueryService orderQueryService;

    @GetMapping
    public ResponseEntity<List<OrderView>> list() {
        return ResponseEntity.ok(orderQueryService.list());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderView> get(@PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(orderQueryService.get(id));
    }
}
