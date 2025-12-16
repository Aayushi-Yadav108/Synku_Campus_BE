package com.synkup.campus.repository;

import com.synkup.campus.model.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends MongoRepository<Course, String> {
    List<Course> findByCampusId(String campusId);
    
    Page<Course> findByCampusId(String campusId, Pageable pageable);
    
    List<Course> findByCampusIdAndCourseNameContainingIgnoreCase(String campusId, String courseName);
}

