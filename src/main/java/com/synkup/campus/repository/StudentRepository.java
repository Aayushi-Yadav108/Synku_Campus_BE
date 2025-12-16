package com.synkup.campus.repository;

import com.synkup.campus.model.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends MongoRepository<Student, String> {
    List<Student> findByCampusId(String campusId);
    
    Page<Student> findByCampusId(String campusId, Pageable pageable);
    
    List<Student> findByCampusIdAndBatch(String campusId, String batch);
    
    List<Student> findByCampusIdAndIsPlacedTrue(String campusId);
    
    Page<Student> findByCampusIdAndIsPlacedTrue(String campusId, Pageable pageable);
    
    Page<Student> findByCampusIdAndIsPlacedFalse(String campusId, Pageable pageable);
    
    Page<Student> findByCampusIdAndBatchOrderByStudentName(String campusId, String batch, Pageable pageable);
    
    List<Student> findByCampusIdAndCourseId(String campusId, String courseId);
}

