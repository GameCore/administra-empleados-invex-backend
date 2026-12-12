package com.invex.employer.infrastructure.adapter.in.web;

import com.invex.employer.application.port.in.EmployerUseCase;
import com.invex.employer.domain.model.Employer;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/employees")
@RateLimiter(name = "employerApi")
public class EmployerController {

    private final EmployerUseCase employerUseCase;

    public EmployerController(EmployerUseCase employerUseCase){
        this.employerUseCase = employerUseCase;
    }

    @GetMapping
    @Bulkhead(name = "employerBulkhead")
    @RateLimiter(name = "employerApi")
    public ResponseEntity<List<EmployerResponse>> getAll() {
        var employs  = employerUseCase.getAll();
        if (employs.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        var response = employs.stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Bulkhead(name = "employerBulkhead")
    @RateLimiter(name = "employerApi")
    public ResponseEntity<EmployerResponse> getById(@PathVariable Long id) {
        var employer = employerUseCase.getEmployerById(id);
        if(employer == null){
            return ResponseEntity.notFound().build();
        }
        var employerResponse = toResponse(employer);
        return ResponseEntity.ok().body(employerResponse);
    }

    @PostMapping
    @Bulkhead(name = "employerBulkhead")
    @RateLimiter(name = "employerApi")
    public ResponseEntity<List<EmployerResponse>> create(@Valid @RequestBody List <EmployerRequest> requests) {
        List<Employer> toCreate = requests.stream()
                .map(this::toDomain)
                .toList();

        var created = employerUseCase.createAll(toCreate);

        var response = created.stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @Bulkhead(name = "employerBulkhead")
    @RateLimiter(name = "employerApi")
    public ResponseEntity<EmployerResponse> updateByIdEmployer(@PathVariable Long id, @RequestBody EmployerRequest request) {
        var employer = toDomain(request);
     var employ = employerUseCase.update(id, employer);
        if (employ == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        var response = toResponse(employ);
        return ResponseEntity.ok().body(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Bulkhead(name = "employerBulkhead")
    @RateLimiter(name = "employerApi")
    public ResponseEntity deleteEmployerById(@PathVariable Long id){
        employerUseCase.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/search")
    @Bulkhead(name = "employerBulkhead")
    @RateLimiter(name = "employerApi")
    public ResponseEntity searchByName(@RequestParam(required = true, defaultValue = "") String name){
        var employers = employerUseCase.searchByName(name);
        if(employers.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        var response = employers.stream().map(this::toResponse).toList();
        return  ResponseEntity.status(HttpStatus.FOUND).body(response);
    }






    private Employer toDomain(EmployerRequest request) {
        return new Employer(
                request.id(),
                request.firstName(),
                request.secondName(),
                request.paternalSurname(),
                request.maternalSurname(),
                request.age(),
                request.female(),
                request.dateBirth(),
                request.position(),
                LocalDateTime.now(),
                true
        );
    }

    private EmployerResponse toResponse(Employer employer) {
        return new EmployerResponse(
                employer.firstName(),
                employer.secondName(),
                employer.paternalSurname(),
                employer.maternalSurname(),
                employer.age(),
                employer.female(),
                employer.dateBirth(),
                employer.position(),
                employer.registrationDate(),
                employer.state()
        );
    }
}
