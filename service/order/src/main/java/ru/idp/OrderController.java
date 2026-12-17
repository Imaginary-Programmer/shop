package ru.idp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public ResponseEntity<List<Order>> list() {
        return new ResponseEntity<>(orderService.list(), HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<Order> get(@PathVariable(name = "id") Long id) {
        return new ResponseEntity<>(orderService.get(id), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Order> create(@RequestParam(name = "productId") Long productId,
                                        @RequestParam(name = "quantity") Integer quantity ) {
        return new ResponseEntity<>(orderService.create(productId, quantity), HttpStatus.OK);
    }
}
