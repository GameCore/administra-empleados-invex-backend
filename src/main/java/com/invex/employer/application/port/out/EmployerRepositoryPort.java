package com.invex.employer.application.port.out;

import com.invex.employer.domain.model.Employer;

import java.util.List;
import java.util.Optional;

public interface EmployerRepositoryPort {
    Employer save(Employer employer);
    List<Employer> saveAll(List<Employer> employers);
    List<Employer> findAllActive();
    Optional<Employer> findActiveById(Long id);
    List<Employer> searchActiveByName(String name);
    void deleteById(Long id);
}
