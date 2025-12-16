package com.synkup.campus.repository;

import com.synkup.campus.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends MongoRepository<Post, String> {
    Page<Post> findByCampusIdAndIsActiveTrueOrderByCreatedAtDesc(String campusId, Pageable pageable);
    
    List<Post> findByCampusIdAndIsActiveTrueOrderByCreatedAtDesc(String campusId);
}

