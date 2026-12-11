package com.invex.employer.infrastructure.adapter.in.web;

import java.time.LocalDate;

public record EmployerResponse(
        String firstName,
        String secondName,
        String paternalSurname,
        String maternalSurname,
        Integer age,
        String female,
        LocalDate dateBirth,
        String position,
        LocalDate registrationDate,
        Boolean state
) {
}