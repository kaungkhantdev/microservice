package com.astronity.catalog;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
public class ExternalApiClient {

    private final RestClient restClient;

    @CircuitBreaker(name = "reviewService", fallbackMethod = "reviewFallback")
    public ReviewResponse fetchReview(Long productId) {
        try {
            return restClient.get()
                    .uri("http://review-service/review/{id}", productId)
                    .retrieve()
                    .body(ReviewResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;   // "no review" is a normal answer, not a failure → doesn't trip the breaker
        }
    }

    public ReviewResponse reviewFallback(Long productId, Throwable t) {
        return new ReviewResponse(null, null, "Review service temporarily unavailable.", null);
    }

    @CircuitBreaker(name = "userService", fallbackMethod = "userFallback")
    public UserResponse fetchUser(Long userId) {
        try {
            return restClient.get()
                    .uri("http://user-service/user/{id}", userId)
                    .retrieve()
                    .body(UserResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }

    public UserResponse userFallback(Long userId, Throwable t) {
        return new UserResponse(userId, "Unknown User");
    }
}