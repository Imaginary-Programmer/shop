package ru.idp.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.simple.JdbcClient;

import javax.sql.DataSource;

/**
 * CQRS: две БД.
 */
@Configuration
public class DatabaseConfig {

    @Bean
    @Primary
    public DataSource writeDataSource(@Value("${db.write.url}") String url,
                                      @Value("${db.write.username}") String username,
                                      @Value("${db.write.password}") String password) {
        return hikari("write-pool", url, username, password);
    }

    @Bean
    public DataSource readDataSource(@Value("${db.read.url}") String url,
                                     @Value("${db.read.username}") String username,
                                     @Value("${db.read.password}") String password) {
        return hikari("read-pool", url, username, password);
    }

    @Bean
    public JdbcClient readJdbcClient(@Qualifier("readDataSource") DataSource readDataSource) {
        return JdbcClient.create(readDataSource);
    }

    private HikariDataSource hikari(String poolName, String url, String username, String password) {
        HikariDataSource ds = new HikariDataSource();
        ds.setPoolName(poolName);
        ds.setJdbcUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);
        return ds;
    }
}
