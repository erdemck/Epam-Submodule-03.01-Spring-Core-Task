package com.epam.gym.model;

import java.time.LocalDate;
import java.util.Objects;

public class Trainee extends User {

    private LocalDate dateOfBirth;
    private String address;

    public Trainee() {
    }

    public Trainee(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        super(firstName, lastName);
        this.dateOfBirth = dateOfBirth;
        this.address = address;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Trainee)) {
            return false;
        }
        Trainee trainee = (Trainee) o;
        return Objects.equals(getUserId(), trainee.getUserId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getUserId());
    }

    @Override
    public String toString() {
        return "Trainee{userId=" + getUserId()
                + ", username='" + getUsername() + '\''
                + ", address='" + address + '\''
                + ", active=" + isActive() + '}';
    }
}
