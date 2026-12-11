package com.invex.employer.infrastructure.adapter.out.persistence;

import com.invex.employer.application.port.out.EmployerRepositoryPort;
import com.invex.employer.domain.model.Employer;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class EmployerPersistenceAdapter implements EmployerRepositoryPort {

    private final EmployerRepository employerRepository;

    public EmployerPersistenceAdapter(EmployerRepository employerRepository) {
        this.employerRepository = employerRepository;
    }

    @Override
    public Employer save(Employer employer) {
        EmployerEntity entity = toEntity(employer);
        EmployerEntity saved = employerRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Employer> saveAll(List<Employer> employers) {
        List<EmployerEntity> entities = employers.stream()
                .map(this::toEntity)
                .toList();

        return employerRepository.saveAll(entities).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Employer> findAllActive() {
        return employerRepository.findAllByStateTrue().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Employer> findActiveById(Long id) {
        return employerRepository.findByIdAndStateTrue(id).map(this::toDomain);    }


    @Override
    public void deleteById(Long id) {
        employerRepository.deleteById(id);
    }

    @Override
    public List<Employer> searchActiveByName(String name) {
        return employerRepository.findByFirstNameContainingIgnoreCaseAndStateTrue(name).stream()
                .map(this::toDomain)
                .toList();
    }

    private EmployerEntity toEntity(Employer employer) {
        EmployerEntity entity = new EmployerEntity();
        entity.setId(employer.id());
        entity.setFirstName(employer.firstName());
        entity.setSecondName(employer.secondName());
        entity.setPaternalSurname(employer.paternalSurname());
        entity.setMaternalSurname(employer.maternalSurname());
        entity.setAge(employer.age());
        entity.setFemale(employer.female());
        entity.setDateBirth(employer.dateBirth());
        entity.setPosition(employer.position());
        entity.setRegistrationDate(employer.registrationDate());
        entity.setState(employer.state());
        return entity;
    }

    private Employer toDomain(EmployerEntity entity) {
        return new Employer(
                entity.getId(),
                entity.getFirstName(),
                entity.getSecondName(),
                entity.getPaternalSurname(),
                entity.getMaternalSurname(),
                entity.getAge(),
                entity.getFemale(),
                entity.getDateBirth(),
                entity.getPosition(),
                entity.getRegistrationDate(),
                entity.getState()
        );
    }

}
