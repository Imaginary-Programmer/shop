package ru.idp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    ProductService pService;

    @GetMapping
    public ResponseEntity<List<Product>> list() {
        return new ResponseEntity<>(pService.list(), HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<Product> get(@PathVariable(name = "id") Long id) {
        return new ResponseEntity<>(pService.get(id), HttpStatus.OK);
    }

    @PostMapping(value = "/{id}/reserve")
    public ResponseEntity<Product> get(@PathVariable(name = "id") Long id,
                                          @RequestParam(name = "quantity", defaultValue = "1") int quantity) {
        return new ResponseEntity<>(pService.reserve(id, quantity), HttpStatus.OK);
    }
}
