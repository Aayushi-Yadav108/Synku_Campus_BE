package com.synkup.campus.repository;

import com.synkup.campus.model.AboutContent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AboutContentRepository extends MongoRepository<AboutContent, String> {
    Optional<AboutContent> findByTitleAndIsActiveTrue(String title);
    
    Optional<AboutContent> findFirstByIsActiveTrueOrderByUpdatedAtDesc();
}

