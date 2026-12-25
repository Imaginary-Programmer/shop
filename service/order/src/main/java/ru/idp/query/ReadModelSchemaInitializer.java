package ru.idp.query;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
public class ReadModelSchemaInitializer {

    private static final Logger log = LoggerFactory.getLogger(ReadModelSchemaInitializer.class);

    @Autowired
    @Qualifier("readJdbcClient")
    private JdbcClient readJdbcClient;

    @PostConstruct
    public void createTableIfNeeded() {
        readJdbcClient.sql("""
                create table if not exists orders_view (
                    id bigint primary key,
                    product_id bigint not null,
                    product_name varchar(255),
                    quantity integer not null,
                    total_price numeric(10, 2),
                    status varchar(64) not null,
                    created_at timestamp not null
                )
                """).update();
        log.info("Таблица read-модели orders_view готова (order_read_db)");
    }
}
