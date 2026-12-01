package com.crm.gym.model;

public class Trainer extends User {

    private Long userId;
    private TrainingType specialization;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public TrainingType getSpecialization() {
        return specialization;
    }

    public void setSpecialization(TrainingType specialization) {
        this.specialization = specialization;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        return userId != null && userId.equals(((Trainer) other).userId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Trainer{userId=" + userId
                + ", username='" + getUsername() + '\''
                + ", firstName='" + getFirstName() + '\''
                + ", lastName='" + getLastName() + '\''
                + ", active=" + isActive()
                + ", specialization=" + specialization
                + '}';
    }
}
