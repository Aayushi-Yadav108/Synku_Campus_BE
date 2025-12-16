package com.synkup.campus.repository;

import com.synkup.campus.model.Alumni;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlumniRepository extends MongoRepository<Alumni, String> {
    List<Alumni> findByCampusId(String campusId);
    
    Page<Alumni> findByCampusId(String campusId, Pageable pageable);
    
    Page<Alumni> findByCampusIdOrderByGraduationYearDesc(String campusId, Pageable pageable);
    
    List<Alumni> findByCampusIdAndGraduationYear(String campusId, String graduationYear);
    
    List<Alumni> findByCampusIdOrderByGraduationYearDesc(String campusId);
}

