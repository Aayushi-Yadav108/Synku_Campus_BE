package com.synkup.campus.repository;

import com.synkup.campus.model.Prospectus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProspectusRepository extends MongoRepository<Prospectus, String> {
    List<Prospectus> findByCampusId(String campusId);
    
    List<Prospectus> findByCampusIdOrderByCreatedAtDesc(String campusId);
    
    List<Prospectus> findByCampusIdAndCourseId(String campusId, String courseId);
    
    List<Prospectus> findByCourseId(String courseId);
    
    List<Prospectus> findByCourseIdOrderByCreatedAtDesc(String courseId);
}

