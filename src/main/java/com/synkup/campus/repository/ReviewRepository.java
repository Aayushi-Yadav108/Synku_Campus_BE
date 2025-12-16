package com.synkup.campus.repository;

import com.synkup.campus.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends MongoRepository<Review, String> {
    Page<Review> findByCampusIdAndIsApprovedTrueOrderByCreatedAtDesc(String campusId, Pageable pageable);
    
    List<Review> findByCampusIdAndIsApprovedTrueOrderByCreatedAtDesc(String campusId);
    
    List<Review> findByIsApprovedFalse();
}

