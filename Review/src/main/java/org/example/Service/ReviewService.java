package org.example.Service;

import lombok.RequiredArgsConstructor;
import org.example.Repository.ReviewRepository;
import org.example.Review;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;

    public Review createReview(Review review) {
        return reviewRepository.save(review);
    }

    public List<Review> getReviewsByProductId(Integer productId) {
        return reviewRepository.findByProductId(productId);
    }

    public Optional<Review> getReviewById(Integer id) {
        return reviewRepository.findById(id);
    }

    public void deleteReview(Integer id) {
        reviewRepository.deleteById(id);
    }

}
