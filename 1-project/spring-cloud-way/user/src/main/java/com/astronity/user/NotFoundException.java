package com.astronity.user;

public class NotFoundException extends RuntimeException {
    public NotFoundException() {
        super("User not found");
    }
}
