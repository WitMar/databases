package org.example.qdrant;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.example.common.model.OrderPayload;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("qdrant")
public class QdrantOrderRepository {
    private static final String COLLECTION = "orders";

    private final QdrantSupportClient supportClient;

    public QdrantOrderRepository(QdrantSupportClient supportClient) {
        this.supportClient = supportClient;
    }

    public void saveAll(List<OrderPayload> orders) {
        for (OrderPayload order : orders) {
            supportClient.upsert(
                    COLLECTION,
                    order.id(),
                    order.description() + " " + order.totalAmount(),
                    Map.of(
                            "id", order.id(),
                            "customerId", order.customerId(),
                            "description", order.description(),
                            "totalAmount", order.totalAmount().toPlainString(),
                            "orderedAt", order.orderedAt().toString()
                    )
            );
        }
    }

    public List<OrderPayload> findByCustomerId(String customerId) {
        return supportClient.findPayloadsByField(COLLECTION, "customerId", customerId).stream()
                .map(this::toOrderRecord)
                .sorted(Comparator.comparing(QdrantOrderRecord::orderedAt))
                .map(record -> new OrderPayload(
                        record.id(),
                        record.customerId(),
                        record.description(),
                        record.totalAmount(),
                        record.orderedAt()
                ))
                .toList();
    }

    private QdrantOrderRecord toOrderRecord(Map<String, Object> payload) {
        return new QdrantOrderRecord(
                String.valueOf(payload.get("id")),
                String.valueOf(payload.get("customerId")),
                String.valueOf(payload.get("description")),
                new BigDecimal(String.valueOf(payload.get("totalAmount"))),
                Instant.parse(String.valueOf(payload.get("orderedAt")))
        );
    }
}


