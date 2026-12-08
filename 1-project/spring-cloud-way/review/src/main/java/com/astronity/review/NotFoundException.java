package com.astronity.review;

public class NotFoundException extends RuntimeException {
    public NotFoundException() {
        super("Review not found");
    }
}
