package ru.idp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInit {

    @Bean
    public CommandLineRunner initProducts(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() == 0) {
                List<Product> products = List.of(
                        new Product(null, "Ноутбук", new BigDecimal("120000.00"), 6),
                        new Product(null, "Смартфон", new BigDecimal("45000.00"), 20),
                        new Product(null, "Наушники", new BigDecimal("7500.00"), 6)
                );

                productRepository.saveAll(products);
            }
        };
    }
}
