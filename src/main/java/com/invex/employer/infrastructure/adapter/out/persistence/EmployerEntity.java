package com.invex.employer.infrastructure.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class EmployerEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String secondName;
    private String paternalSurname;
    private String maternalSurname;
    private Integer age;
    private String female;
    private LocalDate dateBirth;
    private String position;
    @CreationTimestamp
    private LocalDateTime registrationDate;
    private Boolean state;


    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getSecondName() {
        return secondName;
    }

    public void setSecondName(String secondName) {
        this.secondName = secondName;
    }

    public String getPaternalSurname() {
        return paternalSurname;
    }

    public void setPaternalSurname(String paternalSurname) {
        this.paternalSurname = paternalSurname;
    }

    public String getMaternalSurname() {
        return maternalSurname;
    }

    public void setMaternalSurname(String maternalSurname) {
        this.maternalSurname = maternalSurname;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getFemale() {
        return female;
    }

    public void setFemale(String female) {
        this.female = female;
    }

    public LocalDate getDateBirth() {
        return dateBirth;
    }

    public void setDateBirth(LocalDate dateBirth) {
        this.dateBirth = dateBirth;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }

    public Boolean getState() {
        return state;
    }

    public void setState(Boolean state) {
        this.state = state;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public final boolean equals(Object o) {
        if (!(o instanceof EmployerEntity that)) return false;

        return Objects.equals(getId(), that.getId()) && Objects.equals(getFirstName(), that.getFirstName()) && Objects.equals(getSecondName(), that.getSecondName()) && Objects.equals(getPaternalSurname(), that.getPaternalSurname()) && Objects.equals(getMaternalSurname(), that.getMaternalSurname()) && Objects.equals(getAge(), that.getAge()) && Objects.equals(getFemale(), that.getFemale()) && Objects.equals(getDateBirth(), that.getDateBirth()) && Objects.equals(getPosition(), that.getPosition()) && Objects.equals(getRegistrationDate(), that.getRegistrationDate()) && Objects.equals(getState(), that.getState());
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(getId());
        result = 31 * result + Objects.hashCode(getFirstName());
        result = 31 * result + Objects.hashCode(getSecondName());
        result = 31 * result + Objects.hashCode(getPaternalSurname());
        result = 31 * result + Objects.hashCode(getMaternalSurname());
        result = 31 * result + Objects.hashCode(getAge());
        result = 31 * result + Objects.hashCode(getFemale());
        result = 31 * result + Objects.hashCode(getDateBirth());
        result = 31 * result + Objects.hashCode(getPosition());
        result = 31 * result + Objects.hashCode(getRegistrationDate());
        result = 31 * result + Objects.hashCode(getState());
        return result;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("EmployerEntity{");
        sb.append("id=").append(id);
        sb.append(", firstName='").append(firstName).append('\'');
        sb.append(", secondName='").append(secondName).append('\'');
        sb.append(", paternalSurname='").append(paternalSurname).append('\'');
        sb.append(", maternalSurname='").append(maternalSurname).append('\'');
        sb.append(", age=").append(age);
        sb.append(", female='").append(female).append('\'');
        sb.append(", dateBirth=").append(dateBirth);
        sb.append(", position='").append(position).append('\'');
        sb.append(", registrationDate=").append(registrationDate);
        sb.append(", state=").append(state);
        sb.append('}');
        return sb.toString();
    }
}
