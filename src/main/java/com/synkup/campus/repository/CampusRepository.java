package com.synkup.campus.repository;

import com.synkup.campus.model.Campus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CampusRepository extends MongoRepository<Campus, String> {
    Optional<Campus> findByUserId(String userId);
    
    Optional<Campus> findByCampusId(String campusId);
    
    @Query("{ 'campusName': { $regex: ?0, $options: 'i' } }")
    List<Campus> findByCampusNameContaining(String searchTerm);
    
    List<Campus> findByIsPublicTrue();
}

