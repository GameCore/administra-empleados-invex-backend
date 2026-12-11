package com.invex.employer.infrastructure.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployerRepository extends JpaRepository<EmployerEntity,Long> {
    List<EmployerEntity> findAllByStateTrue();
    Optional<EmployerEntity> findByIdAndStateTrue(Long id);
    List<EmployerEntity> findByFirstNameContainingIgnoreCaseAndStateTrue(String firstName);}
