package com.astronity.catalog;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
public class ExternalApiClient {

    private final RestClient restClient;
    private final String reviewUrl;
    private final String userUrl;

    public ExternalApiClient(RestClient restClient,
                             @Value("${clients.review.url}") String reviewUrl,
                             @Value("${clients.user.url}") String userUrl) {
        this.restClient = restClient;
        this.reviewUrl = reviewUrl;
        this.userUrl = userUrl;
    }

    @CircuitBreaker(name = "reviewService", fallbackMethod = "reviewFallback")
    public ReviewResponse fetchReview(Long productId) {
        try {
            return restClient.get()
                    .uri(reviewUrl + "/review/{id}", productId)
                    .retrieve()
                    .body(ReviewResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }

    public ReviewResponse reviewFallback(Long productId, Throwable t) {
        return new ReviewResponse(null, null, "Review service temporarily unavailable.", null);
    }

    @CircuitBreaker(name = "userService", fallbackMethod = "userFallback")
    public UserResponse fetchUser(Long userId) {
        try {
            return restClient.get()
                    .uri(userUrl + "/user/{id}", userId)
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