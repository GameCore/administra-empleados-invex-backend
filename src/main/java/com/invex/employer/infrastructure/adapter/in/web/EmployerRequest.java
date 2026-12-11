package com.invex.employer.infrastructure.adapter.in.web;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record EmployerRequest(
        Long id,
        @NotBlank(message = "First name is required")
        String firstName,
        String secondName,
        @NotBlank(message = "Paternal surname is required")
        String paternalSurname,
        @NotBlank(message = "Maternal surname is required")
        String maternalSurname,
        @NotNull(message = "Age is required")
        @Min(value = 18, message = "Employer must be at least 18 years old")
        Integer age,
        @NotBlank(message = "Gender is required")
        @Pattern(regexp = "^[MF]$", message = "Gender must be M or F")
        String female,
        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
        LocalDate dateBirth,
        @NotBlank(message = "Position is required")
        String position
) {
}