package com.invex.employer.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Employer(
        Long id,
        String firstName,
        String secondName,
        String paternalSurname,
        String maternalSurname,
        Integer age,
        String female,
        LocalDate dateBirth,
        String position,
        LocalDateTime registrationDate,
        Boolean state
) {
    public boolean isLady() {
        return "F".equals(female);
    }

    public boolean isMajor() {
        return age != null && age >= 18;
    }
}
