package com.am.Review;

import java.util.List;

public interface ReviewService {
    List<Review> getAllReviews(Long companyId);
    boolean createReviews(Long companyId,Review review);
    Review getReview(Long reviewId);
    boolean updateReview(Long reviewId,Review review);
    boolean deleteReview(Long reviewId);
}
