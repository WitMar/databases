package org.example.timescaledb;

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
@Profile(DatabaseProfiles.TIMESCALEDB)
public class TimescaleOrderRepository {
    private static final RowMapper<OrderPayload> ORDER_ROW_MAPPER = new OrderRowMapper();

    private final JdbcTemplate jdbcTemplate;

    public TimescaleOrderRepository(@Qualifier("timescaleJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void saveAll(List<OrderPayload> orders) {
        for (OrderPayload order : orders) {
            jdbcTemplate.update(
                    """
                    INSERT INTO orders (id, customer_id, description, total_amount, order_time)
                    VALUES (?, ?, ?, ?, ?)
                    ON CONFLICT (id, order_time) DO UPDATE SET
                        customer_id = EXCLUDED.customer_id,
                        description = EXCLUDED.description,
                        total_amount = EXCLUDED.total_amount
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
                "SELECT id, customer_id, description, total_amount, order_time FROM orders WHERE customer_id = ? ORDER BY order_time",
                ORDER_ROW_MAPPER,
                customerId
        );
    }


    private static class OrderRowMapper implements RowMapper<OrderPayload> {
        @Override
        public OrderPayload mapRow(ResultSet rs, int rowNum) throws SQLException {
            Timestamp orderTime = rs.getTimestamp("order_time");
            return new OrderPayload(
                    rs.getString("id"),
                    rs.getString("customer_id"),
                    rs.getString("description"),
                    rs.getBigDecimal("total_amount"),
                    orderTime.toInstant()
            );
        }
    }
}

