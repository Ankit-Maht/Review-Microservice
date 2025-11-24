package com.am.Review;

import com.am.Review.messaging.ReviewMessageProducer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewMessageProducer reviewMessageProducer;

    public ReviewController(ReviewService reviewService,ReviewMessageProducer reviewMessageProducer) {
        this.reviewService = reviewService;
        this.reviewMessageProducer=reviewMessageProducer;
    }

    @GetMapping
    public ResponseEntity<?> fetchAllReviews(@RequestParam Long companyId){
        return new ResponseEntity<>(reviewService.getAllReviews(companyId), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> addReviews(@RequestParam Long companyId,@RequestBody Review review){
      boolean isReviewSaved = reviewService.createReviews(companyId,review);
      if(isReviewSaved){
          reviewMessageProducer.sendMessage(review);
          return new ResponseEntity<>("Review added successfully!",HttpStatus.CREATED);
      }
      else{
          return new ResponseEntity<>("Review not saved!",HttpStatus.NOT_FOUND);
      }
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<?> getReviewById(@PathVariable Long reviewId){
       return new ResponseEntity<>(reviewService.getReview(reviewId),HttpStatus.OK);
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<?> updateReview(@PathVariable Long reviewId,@RequestBody Review review){
        boolean isReviewUpdated = reviewService.updateReview(reviewId, review);
        if(isReviewUpdated){
            return new ResponseEntity<>("Review updated successfully!",HttpStatus.OK);
        }
        else{
            return  new ResponseEntity<>("Review not updated!",HttpStatus.NOT_FOUND);
        }

    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<?> deleteReview(@PathVariable Long reviewId){
        boolean isReviewDeleted = reviewService.deleteReview(reviewId);
        if(isReviewDeleted){
            return new ResponseEntity<>("Review deleted successfully!",HttpStatus.OK);
        }
        else{
            return  new ResponseEntity<>("Review not deleted!",HttpStatus.NOT_FOUND);
        }

    }

    @GetMapping("/averageRating")
    public Double getAverageReview(@RequestParam  Long companyId){
       List<Review> reviewList = reviewService.getAllReviews(companyId);
       return reviewList.stream().mapToDouble(Review::getRating).average().orElse(0.0);
    }


}
