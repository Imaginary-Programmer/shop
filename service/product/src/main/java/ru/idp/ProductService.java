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
    public Product reserve(Long id, Integer quantity) {
        if (id == null)
            throw new IllegalArgumentException("Id продукта должно быть указано");
        if (quantity == null || quantity <= 0)
            throw new IllegalArgumentException("Количество должно быть больше 0");

        Product product = get(id);
        if (product.getStock() < quantity)
            throw new UnprocessedQuantityException("Запрашиваемое количество для резервирования больше, чем есть в запасах");
        product.setStock(product.getStock() - quantity);
        return product;
    }

    /**
     * Компенсация
     */
    @Transactional
    public Product release(Long id, Integer quantity) {
        if (id == null)
            throw new IllegalArgumentException("Id продукта должно быть указано");
        if (quantity == null || quantity <= 0)
            throw new IllegalArgumentException("Количество должно быть больше 0");

        Product product = get(id);
        product.setStock(product.getStock() + quantity);
        return product;
    }
}
