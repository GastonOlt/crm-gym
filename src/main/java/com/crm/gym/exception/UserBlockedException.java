package com.crm.gym.exception;

public class UserBlockedException extends RuntimeException {

    public UserBlockedException() {
        super("User is temporarily blocked after too many failed logins, try again later");
    }
}
