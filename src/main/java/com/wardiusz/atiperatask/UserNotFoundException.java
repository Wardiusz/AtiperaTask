package com.wardiusz.atiperatask;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String username) {
        super("User '%s' was not found".formatted(username));
    }
}
