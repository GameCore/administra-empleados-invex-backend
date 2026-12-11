package com.invex.employer.application.port.out;

import com.invex.employer.domain.model.Employer;

import java.util.List;
import java.util.Optional;

public interface EmployerRepositoryPort {
    Employer save(Employer employer);
    List<Employer> saveAll(List<Employer> employers);
    List<Employer> findAll();
    Optional<Employer> findById(Long id);
    boolean existsById(Long id);
    void deleteById(Long id);
    List<Employer> findByFirstNameContainingIgnoreCase(String name);
}
