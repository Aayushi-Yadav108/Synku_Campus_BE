package com.synkup.campus.repository;

import com.synkup.campus.model.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompanyRepository extends MongoRepository<Company, String> {
    List<Company> findByCampusId(String campusId);
    
    Page<Company> findByCampusId(String campusId, Pageable pageable);
    
    Page<Company> findByCampusIdOrderByVisitedDateDesc(String campusId, Pageable pageable);
    
    List<Company> findByCampusIdOrderByVisitedDateDesc(String campusId);
    
    @org.springframework.data.mongodb.repository.Query("{ 'companyName': { $regex: ?0, $options: 'i' } }")
    List<Company> findByCompanyNameContaining(String searchTerm);
    
    List<Company> findAll();
}

