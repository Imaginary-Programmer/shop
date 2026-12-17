package ru.idp;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository repository;

    public List<Product> list() {
        return repository.findAll(Sort.by("id"));
    }

    public Product get(Long id) {
        return repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Продукт не был найден"));
    }

    @Transactional
    public Product reserve(Long id, int quantity) {
        Product product = get(id);
        Integer stock = product.getStock();
        if (stock < quantity) throw new UnprocessedQuantityException("Запрашиваемое количество для резервирования больше, чем есть в запасах");
        product.setStock(stock - quantity);
        return product;
    }
}
