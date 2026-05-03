package org.example.qdrant;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QdrantSupportClientTest {

    @Test
    void convertsNonUuidBusinessIdsToDeterministicUuidPointIds() {
        String sourceId = "cust-bcf16dad-7350-4cc0-9898-ac80d68853dc";
        String pointId = QdrantSupportClient.toQdrantPointId("customers", sourceId);
        String repeatedPointId = QdrantSupportClient.toQdrantPointId("customers", sourceId);

        assertEquals(pointId, repeatedPointId);
        assertEquals(pointId, UUID.fromString(pointId).toString());
    }

    @Test
    void keepsValidUuidPointIdsUnchanged() {
        String sourceId = "bcf16dad-7350-4cc0-9898-ac80d68853dc";

        assertEquals(sourceId, QdrantSupportClient.toQdrantPointId("customers", sourceId));
    }

    @Test
    void namespacesDerivedPointIdsByCollection() {
        String customerPointId = QdrantSupportClient.toQdrantPointId("customers", "shared-id");
        String orderPointId = QdrantSupportClient.toQdrantPointId("orders", "shared-id");

        assertNotEquals(customerPointId, orderPointId);
    }

    @Test
    void rejectsBlankPointIds() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> QdrantSupportClient.toQdrantPointId("customers", " ")
        );

        assertEquals("Qdrant point ID must not be blank", exception.getMessage());
    }
}
