package org.example.timescaledb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import org.example.common.DatabaseProfiles;
import org.example.common.model.CustomerPayload;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
@Profile(DatabaseProfiles.TIMESCALEDB)
public class TimescaleCustomerRepository implements TimescaleCustomerStore {
    private static final RowMapper<CustomerPayload> CUSTOMER_ROW_MAPPER = new CustomerRowMapper();

    private final JdbcTemplate jdbcTemplate;

    public TimescaleCustomerRepository(@Qualifier("timescaleJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void save(CustomerPayload customer) {
        jdbcTemplate.update(
                """
                INSERT INTO customers (id, name, email)
                VALUES (?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, email = EXCLUDED.email
                """,
                customer.id(),
                customer.name(),
                customer.email()
        );
    }

    @Override
    public Optional<CustomerPayload> findById(String customerId) {
        return jdbcTemplate.query(
                        "SELECT id, name, email FROM customers WHERE id = ?",
                        CUSTOMER_ROW_MAPPER,
                        customerId
                )
                .stream()
                .findFirst();
    }

    private static class CustomerRowMapper implements RowMapper<CustomerPayload> {
        @Override
        public CustomerPayload mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new CustomerPayload(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("email")
            );
        }
    }
}
