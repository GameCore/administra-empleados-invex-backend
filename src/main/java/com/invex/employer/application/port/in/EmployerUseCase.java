package com.invex.employer.application.port.in;

import com.invex.employer.domain.model.Employer;

import java.util.List;

public interface EmployerUseCase {

    Employer create(Employer employer);
    List<Employer> getAll();
    List<Employer> createAll(List<Employer> employer);
    Employer update(Long id, Employer employer);
    Employer deleteById(Long id);
    List<Employer> searchByName(String name);
    Employer getEmployerById(Long id);
}
