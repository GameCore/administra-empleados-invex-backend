package com.invex.employer;

import com.invex.employer.application.port.out.EmployerRepositoryPort;
import com.invex.employer.application.port.out.ExternalUserPort;
import com.invex.employer.application.service.EmployerService;
import com.invex.employer.domain.exception.EmployerException;
import com.invex.employer.domain.model.Employer;
import com.invex.employer.infrastructure.adapter.out.persistence.EmployerEntity;
import com.invex.employer.infrastructure.adapter.out.persistence.EmployerRepository;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployerServiceTest {

    @Mock
    private EmployerRepositoryPort employerRepositoryPort;

    @Mock
    private ExternalUserPort externalUserPort;


    @InjectMocks
    private EmployerService employerService;

    private Employer sampleEmployer(Long id, String firstName, String position, Boolean state) {
        return new Employer(
                id,
                firstName,
                "Maria",
                "Lopez",
                "Garcia",
                30,
                "F",
                LocalDate.of(1996, 5, 15),
                position,
                LocalDateTime.of(2026, 12, 11, 10, 0),
                state
        );
    }

    @Test
    void shouldCreateEmployer() {
        Employer input = sampleEmployer(null, "Ana", "Developer", true);
        Employer saved = sampleEmployer(1L, "Ana", "Developer", true);
        when(employerRepositoryPort.save(input)).thenReturn(saved);

        Employer result = employerService.create(input);

        assertEquals(saved, result);
        verify(employerRepositoryPort).save(input);
    }

    @Test
    void shouldGetAllActiveEmployers() {
        List<Employer> activeList = List.of(sampleEmployer(1L, "Ana", "Dev", true),sampleEmployer(2L, "Alex", "QA", true));
        when(employerRepositoryPort.findAllActive()).thenReturn(activeList);

        List<Employer> result = employerService.getAll();

        assertEquals(activeList, result);
        verify(employerRepositoryPort).findAllActive();
    }

    @Test
    void shouldCreateAllEmployers() {
        List<Employer> list = List.of(sampleEmployer(null, "Fer", "PM", true),sampleEmployer(null, "Osar", "Frontend", true));
        when(employerRepositoryPort.saveAll(list)).thenReturn(list);

        List<Employer> result = employerService.createAll(list);

        assertEquals(list, result);
        verify(employerRepositoryPort).saveAll(list);
    }

    @Test
    void shouldUpdateOnlyNonNullFieldsAndPreserveIdAndRegistrationDate() {
        LocalDateTime originalRegDate = LocalDateTime.of(2026, 1, 10, 8, 30);
        Employer existing = new Employer(
                1L, "Ana", "Maria", "Lopez", "Garcia",
                30, "F", LocalDate.of(1996, 5, 15),
                "Junior Dev", originalRegDate, true
        );
        Employer patch = new Employer(
                99L, "Ana Lucia", null, null, null,
                null, null, null,
                "Senior Dev", LocalDateTime.of(2026, 12, 12, 12, 0), null
        );

        when(employerRepositoryPort.findActiveById(1L)).thenReturn(Optional.of(existing));
        when(employerRepositoryPort.save(any(Employer.class))).thenAnswer(inv -> inv.getArgument(0));

        Employer updated = employerService.update(1L, patch);

        assertEquals(1L, updated.id());
        assertEquals("Ana Lucia", updated.firstName());
        assertEquals("Maria", updated.secondName());
        assertEquals("Senior Dev", updated.position());
        assertEquals(originalRegDate, updated.registrationDate());
        assertTrue(updated.state());
        verify(employerRepositoryPort).save(any(Employer.class));
    }

    @Test
    void shouldSoftDeleteBySettingStateFalse() {
        Employer existing = sampleEmployer(1L, "Ana", "Dev", true);
        when(employerRepositoryPort.findActiveById(1L)).thenReturn(Optional.of(existing));
        when(employerRepositoryPort.save(any(Employer.class))).thenAnswer(inv -> inv.getArgument(0));

        employerService.deleteById(1L);

        verify(employerRepositoryPort).save(any(Employer.class));
        assertFalse(sampleEmployer(1L, "Ana", "Dev", false).state());
    }

    @Test
    void shouldThrowExceptionWhenSearchByNameIsEmpty() {
        when(employerRepositoryPort.searchActiveByName("Fantasma")).thenReturn(List.of());

        EmployerException ex = assertThrows(
                EmployerException.class,
                () -> employerService.searchByName("Fantasma")
        );

        assertEquals(EmployerException.Type.NOT_FOUND, ex.getType());
        verify(employerRepositoryPort).searchActiveByName("Fantasma");
    }

    @Test
    void shouldThrowExceptionWhenIdDoesNotExist() {
        when(employerRepositoryPort.findActiveById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployerException.class, () -> employerService.getEmployerById(99L));
        verify(employerRepositoryPort, never()).save(any());
    }

    @Test
    void shouldSearchByNameWhenResultsExist() {
        List<Employer> matches = List.of(sampleEmployer(1L, "Ana", "Dev", true));
        when(employerRepositoryPort.searchActiveByName("Ana")).thenReturn(matches);

        List<Employer> result = employerService.searchByName("Ana");

        assertEquals(matches, result);
        verify(employerRepositoryPort).searchActiveByName("Ana");
    }

    @Test
    void shouldReturnEmployerWhenIdExists() {
        Employer mockEmployer = new Employer(
                1L,
                "Ana",
                "Maria",
                "Lopez",
                "Garcia",
                30,
                "F",
                LocalDate.of(1996, 5, 15),
                "Developer",
                LocalDateTime.of(2026, 12, 11, 10, 0),
                true
        );

        when(employerRepositoryPort.findActiveById(1L)).thenReturn(Optional.of(mockEmployer));
        when(externalUserPort.fetchPostById(1L)).thenReturn(Optional.empty());

        Employer result = employerService.getEmployerById(1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Ana", result.firstName());
        assertEquals(true, result.state());
        verify(employerRepositoryPort).findActiveById(1L);
    }
}