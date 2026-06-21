package com.epam.gym.model;

import java.util.Objects;

public class Trainer extends User {

    private TrainingType specialization;

    public Trainer() {
    }

    public Trainer(String firstName, String lastName, TrainingType specialization) {
        super(firstName, lastName);
        this.specialization = specialization;
    }

    public TrainingType getSpecialization() {
        return specialization;
    }

    public void setSpecialization(TrainingType specialization) {
        this.specialization = specialization;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Trainer)) {
            return false;
        }
        Trainer trainer = (Trainer) o;
        return Objects.equals(getUserId(), trainer.getUserId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getUserId());
    }

    @Override
    public String toString() {
        return "Trainer{userId=" + getUserId()
                + ", username='" + getUsername() + '\''
                + ", specialization=" + specialization
                + ", active=" + isActive() + '}';
    }
}
