package com.astronity.review;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;

    public Review getOneByProductId(Long id) {
        return reviewRepository.findFirstByProductId(id).orElseThrow(NotFoundException::new);
    }
}
