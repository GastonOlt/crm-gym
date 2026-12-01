package com.crm.gym.model;

import java.time.LocalDate;

public class Trainee extends User {

    private Long userId;
    private LocalDate dateOfBirth;
    private String address;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        return userId != null && userId.equals(((Trainee) other).userId);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Trainee{userId=" + userId
                + ", username='" + getUsername() + '\''
                + ", firstName='" + getFirstName() + '\''
                + ", lastName='" + getLastName() + '\''
                + ", active=" + isActive()
                + ", dateOfBirth=" + dateOfBirth
                + ", address='" + address + '\''
                + '}';
    }
}
