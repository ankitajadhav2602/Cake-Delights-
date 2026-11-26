
package com.cakedelight.rating_service.controller;

import com.cakedelight.rating_service.entity.Rating;
import com.cakedelight.rating_service.repository.RatingRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {

    private final RatingRepository ratingRepository;

    public RatingController(RatingRepository ratingRepository) {
        this.ratingRepository = ratingRepository;
    }

    @PostMapping("give")
    public ResponseEntity<?> addRating(@RequestBody Rating rating) {

        if (rating.getCakeId() == null ||
                rating.getCustomerId() == null ||
                rating.getStars() == null ||
                rating.getStars() < 1 ||
                rating.getStars() > 5) {

            return ResponseEntity.badRequest()
                    .body("Cake ID, Customer ID and stars (1-5) are required");
        }

        rating.setId(null);

        return ResponseEntity.ok(ratingRepository.save(rating));
    }

    @GetMapping("/cake/{cakeId}")
    public List<Rating> getRatingsByCake(
            @PathVariable Long cakeId) {

        return ratingRepository.findByCakeId(cakeId);
    }

    @GetMapping("/cake/{cakeId}/average")
    public Map<String, Object> getAverageRating(
            @PathVariable Long cakeId) {

        List<Rating> ratings = ratingRepository.findByCakeId(cakeId);

        double average = ratings.stream()
                .mapToInt(Rating::getStars)
                .average()
                .orElse(0.0);

        average = Math.round(average * 100.0) / 100.0;

        return Map.of(
                "cakeId", cakeId,
                "averageRating", average
        );
    }
}
