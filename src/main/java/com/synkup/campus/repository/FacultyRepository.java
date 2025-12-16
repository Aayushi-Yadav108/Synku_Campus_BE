package com.synkup.campus.repository;

import com.synkup.campus.model.Faculty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FacultyRepository extends MongoRepository<Faculty, String> {
    List<Faculty> findByCampusId(String campusId);
    
    Page<Faculty> findByCampusId(String campusId, Pageable pageable);
    
    Optional<Faculty> findByEmail(String email);
    
    boolean existsByEmail(String email);
}

