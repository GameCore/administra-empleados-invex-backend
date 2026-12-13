package com.invex.employer.application.port.out;

import java.util.Optional;

public interface ExternalUserPort {
    Optional<ExternalUser> fetchPostById(Long id);

    record ExternalUser(Long userId, Long id,  String title, String body) {}
}