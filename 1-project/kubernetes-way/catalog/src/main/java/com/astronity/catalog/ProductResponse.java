package com.astronity.catalog;

public record ProductResponse(
        Long id,
        String name,
        String description,
        ReviewResponse review,
        UserResponse user
) {}
