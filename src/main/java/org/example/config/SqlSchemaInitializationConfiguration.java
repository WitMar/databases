package org.example.config;

import org.example.common.DatabaseProfiles;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class SqlSchemaInitializationConfiguration {

    @Bean
    @Profile(DatabaseProfiles.MYSQL)
    public ApplicationRunner mysqlSchemaInitializer(@Qualifier("mysqlJdbcTemplate") JdbcTemplate jdbcTemplate) {
        return args -> {
            jdbcTemplate.execute(
                    """
                    CREATE TABLE IF NOT EXISTS customers (
                        id VARCHAR(64) PRIMARY KEY,
                        name VARCHAR(255) NOT NULL,
                        email VARCHAR(255) NOT NULL
                    )
                    """
            );

            jdbcTemplate.execute(
                    """
                    CREATE TABLE IF NOT EXISTS orders (
                        id VARCHAR(64) PRIMARY KEY,
                        customer_id VARCHAR(64) NOT NULL,
                        description VARCHAR(255) NOT NULL,
                        total_amount DECIMAL(12,2) NOT NULL,
                        ordered_at TIMESTAMP(6) NOT NULL,
                        CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers (id),
                        INDEX idx_orders_customer_id_ordered_at (customer_id, ordered_at)
                    )
                    """
            );
        };
    }

    @Bean
    @Profile(DatabaseProfiles.TIMESCALEDB)
    public ApplicationRunner timescaleSchemaInitializer(@Qualifier("timescaleJdbcTemplate") JdbcTemplate jdbcTemplate) {
        return args -> {
            jdbcTemplate.execute("CREATE EXTENSION IF NOT EXISTS timescaledb");

            jdbcTemplate.execute(
                    """
                    CREATE TABLE IF NOT EXISTS customers (
                        id VARCHAR(64) PRIMARY KEY,
                        name VARCHAR(255) NOT NULL,
                        email VARCHAR(255) NOT NULL
                    )
                    """
            );

            jdbcTemplate.execute(
                    """
                    CREATE TABLE IF NOT EXISTS orders (
                        id VARCHAR(64) NOT NULL,
                        customer_id VARCHAR(64) NOT NULL,
                        description VARCHAR(255) NOT NULL,
                        total_amount NUMERIC(12,2) NOT NULL,
                        order_time TIMESTAMP WITHOUT TIME ZONE NOT NULL,
                        PRIMARY KEY (id, order_time),
                        CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers (id)
                    )
                    """
            );

            jdbcTemplate.execute("SELECT create_hypertable('orders', 'order_time', if_not_exists => TRUE)");
            jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_timescale_orders_customer_id_time ON orders (customer_id, order_time DESC)");
        };
    }
}


