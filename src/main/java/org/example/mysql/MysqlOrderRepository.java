package org.example.mysql;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import org.example.common.DatabaseProfiles;
import org.example.common.model.OrderPayload;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
@Profile(DatabaseProfiles.MYSQL)
public class MysqlOrderRepository {
    private static final RowMapper<OrderPayload> ORDER_ROW_MAPPER = new OrderRowMapper();

    private final JdbcTemplate jdbcTemplate;

    public MysqlOrderRepository(@Qualifier("mysqlJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void saveAll(List<OrderPayload> orders) {
        for (OrderPayload order : orders) {
            jdbcTemplate.update(
                    """
                    INSERT INTO orders (id, customer_id, description, total_amount, ordered_at)
                    VALUES (?, ?, ?, ?, ?)
                    ON DUPLICATE KEY UPDATE
                        customer_id = VALUES(customer_id),
                        description = VALUES(description),
                        total_amount = VALUES(total_amount),
                        ordered_at = VALUES(ordered_at)
                    """,
                    order.id(),
                    order.customerId(),
                    order.description(),
                    order.totalAmount(),
                    Timestamp.from(order.orderedAt())
            );
        }
    }

    public List<OrderPayload> findByCustomerId(String customerId) {
        return jdbcTemplate.query(
                "SELECT id, customer_id, description, total_amount, ordered_at FROM orders WHERE customer_id = ? ORDER BY ordered_at",
                ORDER_ROW_MAPPER,
                customerId
        );
    }


    private static class OrderRowMapper implements RowMapper<OrderPayload> {
        @Override
        public OrderPayload mapRow(ResultSet rs, int rowNum) throws SQLException {
            Timestamp orderedAt = rs.getTimestamp("ordered_at");
            return new OrderPayload(
                    rs.getString("id"),
                    rs.getString("customer_id"),
                    rs.getString("description"),
                    rs.getBigDecimal("total_amount"),
                    orderedAt.toInstant()
            );
        }
    }
}

