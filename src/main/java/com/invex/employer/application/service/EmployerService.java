package com.invex.employer.application.service;

import com.invex.employer.application.port.in.EmployerUseCase;
import com.invex.employer.application.port.out.EmployerRepositoryPort;
import com.invex.employer.domain.model.Employer;

import java.util.List;

public class EmployerService implements EmployerUseCase {

    final private EmployerRepositoryPort employerRepositoryPort;

    public EmployerService(EmployerRepositoryPort employerRepositoryPort){
        this.employerRepositoryPort = employerRepositoryPort;
    }


    @Override
    public Employer create(Employer employer) {
       return employerRepositoryPort.save(employer);
    }

    @Override
    public List<Employer> getAll() {
        return employerRepositoryPort.findAll();
    }

    @Override
    public List<Employer> createAll(List<Employer> employer) {
        return employerRepositoryPort.saveAll(employer);
    }

    @Override
    public Employer update(Long id, Employer employer) {
        Employer existing = getEmployerById(id);
        Employer updated = new Employer(
                employer.firstName() != null ? employer.firstName() : existing.firstName(),
                employer.secondName() != null ? employer.secondName() : existing.secondName(),
                employer.paternalSurname() != null ? employer.paternalSurname() : existing.paternalSurname(),
                employer.maternalSurname() != null ? employer.maternalSurname() : existing.maternalSurname(),
                employer.age() != null ? employer.age() : existing.age(),
                employer.female() != null ? employer.female() : existing.female(),
                employer.dateBirth() != null ? employer.dateBirth() : existing.dateBirth(),
                employer.position() != null ? employer.position() : existing.position(),
                existing.registrationDate(),
                employer.state() != null ? employer.state() : existing.state()
        );
        return employerRepositoryPort.save(updated);
    }
    @Override
    public Employer deleteById(Long id) {
        return null;
    }

    @Override
    public List<Employer> searchByName(String name) {
        return List.of();
    }

    @Override
    public Employer getEmployerById(Long id) {
        return employerRepositoryPort.findById(id)
                .orElseThrow(() -> new RuntimeException("Employer not found with id: " + id));
    }
}
