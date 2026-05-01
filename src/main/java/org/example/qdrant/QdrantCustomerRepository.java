package org.example.qdrant;

import java.util.Map;
import java.util.Optional;

import org.example.common.model.CustomerPayload;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("qdrant")
public class QdrantCustomerRepository {
    private static final String COLLECTION = "customers";

    private final QdrantSupportClient supportClient;

    public QdrantCustomerRepository(QdrantSupportClient supportClient) {
        this.supportClient = supportClient;
    }

    public void save(CustomerPayload customer) {
        supportClient.upsert(
                COLLECTION,
                customer.id(),
                customer.name() + " " + customer.email(),
                Map.of(
                        "id", customer.id(),
                        "name", customer.name(),
                        "email", customer.email()
                )
        );
    }

    public Optional<CustomerPayload> findById(String customerId) {
        return supportClient.findPayloadById(COLLECTION, customerId)
                .map(this::toCustomerRecord)
                .map(record -> new CustomerPayload(record.id(), record.name(), record.email()));
    }

    private QdrantCustomerRecord toCustomerRecord(Map<String, Object> payload) {
        return new QdrantCustomerRecord(
                String.valueOf(payload.get("id")),
                String.valueOf(payload.get("name")),
                String.valueOf(payload.get("email"))
        );
    }
}

