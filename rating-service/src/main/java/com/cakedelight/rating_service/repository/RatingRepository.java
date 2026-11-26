
package com.cakedelight.rating_service.repository;

import com.cakedelight.rating_service.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingRepository
        extends JpaRepository<Rating, Long> {

    List<Rating> findByCakeId(Long cakeId);
}
