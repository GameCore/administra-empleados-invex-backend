package com.invex.employer.infrastructure.adapter.out.external;

import com.invex.employer.application.port.out.ExternalUserPort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Component
public class JsonPlaceholderUserAdapter implements ExternalUserPort {

    private static final Logger log = LoggerFactory.getLogger(JsonPlaceholderUserAdapter.class);

    private final JsonPlaceholderClient client;

    public JsonPlaceholderUserAdapter(JsonPlaceholderClient client) {
        this.client = client;
    }

    @Override
    @CircuitBreaker(name = "externalUsersCb", fallbackMethod = "fallbackPostById" )
    @Retry(name = "externalUsersRetry")
    public Optional<ExternalUser> fetchPostById(Long id) {
        Optional<JsonPlaceholderClient.PlaceholderUserDto> response = client.getPostById(id);

        return response.map(u -> new ExternalUser(
                u.userId(),
                u.id(),
                u.title(),
                u.body()
        ));
    }

    private Optional<ExternalUser> fallbackPostById(Long id, Throwable ex) {
        log.warn("Fallback triggered for post id={} via OpenFeign: {}", id, ex.getMessage());

        return Optional.empty();
    }
}