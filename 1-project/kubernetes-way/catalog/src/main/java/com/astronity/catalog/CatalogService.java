package com.astronity.catalog;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final ProductRepository productRepository;
    private final ExternalApiClient externalApiClient;

    public ProductResponse findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));

        ReviewResponse review = externalApiClient.fetchReview(id);
        UserResponse user = (review == null || review.userId() == null)
                ? null
                : externalApiClient.fetchUser(review.userId());

        return new ProductResponse(product.getId(), product.getName(), product.getDescription(), review, user);
    }
}
