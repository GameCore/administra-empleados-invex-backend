package com.invex.employer.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployerRepository extends JpaRepository<EmployerEntity,Long> {
    List<EmployerEntity> findByFirstNameContainingIgnoreCase(String firstName);
}
