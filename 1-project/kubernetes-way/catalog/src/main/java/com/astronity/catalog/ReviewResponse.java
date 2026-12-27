package com.astronity.catalog;

public record ReviewResponse(
        Long id,
        String title,
        String content,
        Long userId
) {
}
