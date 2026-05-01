package org.example.config;

import org.example.common.DatabaseProfiles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.client.RestClient;

@Configuration
@Profile(DatabaseProfiles.QDRANT)
public class HttpClientConfiguration {

    @Bean("qdrantRestClient")
    public RestClient qdrantRestClient(RestClient.Builder builder, QdrantClientProperties properties) {
        return builder.baseUrl(properties.getBaseUrl()).build();
    }
}

