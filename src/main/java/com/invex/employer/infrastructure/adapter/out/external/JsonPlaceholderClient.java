package com.invex.employer.infrastructure.adapter.out.external;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@FeignClient(
        name = "jsonplaceholder-users",
        url = "${external.jsonplaceholder.base-url:https://jsonplaceholder.typicode.com}"
)
public interface JsonPlaceholderClient {

    @GetMapping("/posts/{id}")
    Optional<PlaceholderUserDto> getPostById(@PathVariable("id") Long id);

    record PlaceholderUserDto(Long userId, Long id, String title, String body) {}
}