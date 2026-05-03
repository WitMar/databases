package org.example.qdrant;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
@Profile("qdrant")
public class QdrantSupportClient {
    private static final int VECTOR_SIZE = 8;

    private final RestClient restClient;
    private final Set<String> initializedCollections = ConcurrentHashMap.newKeySet();

    public QdrantSupportClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public void upsert(String collectionName, String pointId, String sourceText, Map<String, Object> payload) {
        ensureCollection(collectionName);
        String qdrantPointId = toQdrantPointId(collectionName, pointId);
        restClient.put()
                .uri("/collections/{collection}/points?wait=true", collectionName)
                .body(Map.of(
                        "points", List.of(Map.of(
                                "id", qdrantPointId,
                                "vector", vectorize(sourceText),
                                "payload", payload
                        ))
                ))
                .retrieve()
                .toBodilessEntity();
    }

    public Optional<Map<String, Object>> findPayloadById(String collectionName, String pointId) {
        ensureCollection(collectionName);
        String qdrantPointId = toQdrantPointId(collectionName, pointId);
        Map<?, ?> response;
        try {
            response = restClient.get()
                    .uri("/collections/{collection}/points/{id}?with_payload=true", collectionName, qdrantPointId)
                    .retrieve()
                    .body(Map.class);
        } catch (HttpClientErrorException.NotFound exception) {
            return Optional.empty();
        }
        if (response == null) {
            return Optional.empty();
        }
        Object result = response.get("result");
        if (!(result instanceof Map<?, ?> resultMap)) {
            return Optional.empty();
        }
        return extractPayload(resultMap);
    }

    public List<Map<String, Object>> findPayloadsByField(String collectionName, String fieldName, Object value) {
        ensureCollection(collectionName);
        Map<?, ?> response = restClient.post()
                .uri("/collections/{collection}/points/scroll", collectionName)
                .body(Map.of(
                        "filter", Map.of(
                                "must", List.of(Map.of(
                                        "key", fieldName,
                                        "match", Map.of("value", value)
                                ))
                        ),
                        "with_payload", true,
                        "limit", 512
                ))
                .retrieve()
                .body(Map.class);
        if (response == null) {
            return List.of();
        }
        Object result = response.get("result");
        if (!(result instanceof Map<?, ?> resultMap)) {
            return List.of();
        }
        Object points = resultMap.get("points");
        if (!(points instanceof List<?> pointList)) {
            return List.of();
        }
        return pointList.stream()
                .filter(Map.class::isInstance)
                .map(Map.class::cast)
                .map(this::extractPayload)
                .flatMap(Optional::stream)
                .toList();
    }

    private void ensureCollection(String collectionName) {
        if (initializedCollections.contains(collectionName)) {
            return;
        }
        synchronized (initializedCollections) {
            if (initializedCollections.contains(collectionName)) {
                return;
            }
            try {
                restClient.get()
                        .uri("/collections/{collection}", collectionName)
                        .retrieve()
                        .toBodilessEntity();
            } catch (HttpClientErrorException.NotFound exception) {
                restClient.put()
                        .uri("/collections/{collection}", collectionName)
                        .body(Map.of(
                                "vectors", Map.of(
                                        "size", VECTOR_SIZE,
                                        "distance", "Cosine"
                                )
                        ))
                        .retrieve()
                        .toBodilessEntity();
            }
            initializedCollections.add(collectionName);
        }
    }

    private Optional<Map<String, Object>> extractPayload(Map<?, ?> point) {
        Object payload = point.get("payload");
        if (payload instanceof Map<?, ?> payloadMap) {
            @SuppressWarnings("unchecked")
            Map<String, Object> typedPayload = (Map<String, Object>) payloadMap;
            return Optional.of(typedPayload);
        }
        return Optional.empty();
    }

    static String toQdrantPointId(String collectionName, String pointId) {
        if (pointId == null || pointId.isBlank()) {
            throw new IllegalArgumentException("Qdrant point ID must not be blank");
        }
        try {
            return UUID.fromString(pointId).toString();
        } catch (IllegalArgumentException ignored) {
            return UUID.nameUUIDFromBytes((collectionName + ":" + pointId).getBytes(StandardCharsets.UTF_8)).toString();
        }
    }

    private List<Double> vectorize(String value) {
        MessageDigest digest = digest();
        byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
        List<Double> vector = new ArrayList<>(VECTOR_SIZE);
        for (int index = 0; index < VECTOR_SIZE; index++) {
            int offset = index * 4;
            int raw = ((bytes[offset] & 0xFF) << 24)
                    | ((bytes[offset + 1] & 0xFF) << 16)
                    | ((bytes[offset + 2] & 0xFF) << 8)
                    | (bytes[offset + 3] & 0xFF);
            vector.add(raw / (double) Integer.MAX_VALUE);
        }
        return vector;
    }

    private MessageDigest digest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 digest is not available", exception);
        }
    }
}

