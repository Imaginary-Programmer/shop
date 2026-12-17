package ru.idp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    ProductService productService;

    @GetMapping
    public ResponseEntity<List<Product>> list() {
        return ResponseEntity.ok(productService.list());
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<Product> get(@PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(productService.get(id));
    }

    @PostMapping(value = "/{id}/reserve")
    public ResponseEntity<Product> reserve(@PathVariable(name = "id") Long id,
                                          @RequestParam(name = "quantity") Integer quantity) {
        return ResponseEntity.ok(productService.reserve(id, quantity));
    }

    @PostMapping(value = "/{id}/release")
    public ResponseEntity<Product> release(@PathVariable(name = "id") Long id,
                                           @RequestParam(name = "quantity") Integer quantity) {
        return ResponseEntity.ok(productService.release(id, quantity));
    }
}
