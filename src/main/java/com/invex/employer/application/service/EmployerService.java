package com.invex.employer.application.service;

import com.invex.employer.application.port.in.EmployerUseCase;
import com.invex.employer.application.port.out.EmployerRepositoryPort;
import com.invex.employer.application.port.out.ExternalUserPort;
import com.invex.employer.domain.exception.EmployerException;
import com.invex.employer.domain.model.Employer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployerService implements EmployerUseCase {
    private static final Logger log = LoggerFactory.getLogger(EmployerService.class);

     private final EmployerRepositoryPort employerRepositoryPort;
     private final ExternalUserPort externalUserPort;

    public EmployerService(EmployerRepositoryPort employerRepositoryPort, ExternalUserPort externalUserPort){
        this.employerRepositoryPort = employerRepositoryPort;
        this.externalUserPort = externalUserPort;
    }


    @Override
    public Employer create(Employer employer) {
       return employerRepositoryPort.save(employer);
    }

    @Override
    public List<Employer> getAll() {
        return employerRepositoryPort.findAllActive();
    }

    @Override
    public List<Employer> createAll(List<Employer> employer) {
        return employerRepositoryPort.saveAll(employer);
    }

    @Override
    public Employer update(Long id, Employer employer) {
        Employer existing = getEmployerById(id);
        Employer updated = new Employer(
                existing.id(),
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
    public void deleteById(Long id) {
        Employer existing = getEmployerById(id);
        Employer inactivated = new Employer(
                existing.id(),
                existing.firstName(),
                existing.secondName(),
                existing.paternalSurname(),
                existing.maternalSurname(),
                existing.age(),
                existing.female(),
                existing.dateBirth(),
                existing.position(),
                existing.registrationDate(),
                false
        );
        employerRepositoryPort.save(inactivated);
    }
    @Override
    public List<Employer> searchByName(String name) {
        var employers = employerRepositoryPort.searchActiveByName(name);
        if(employers.isEmpty()){
            throw new EmployerException("Employer not found by name: " + name,
                    EmployerException.Type.NOT_FOUND);
        }
        return employers;
    }

    @Override
    public Employer getEmployerById(Long id) {
        externalUserPort.fetchPostById(id).ifPresent(externalUser -> log.info("External post fetched for id={}: {}", id, externalUser));
        return employerRepositoryPort.findActiveById(id)
                .orElseThrow(() -> new EmployerException(id));
    }
}
