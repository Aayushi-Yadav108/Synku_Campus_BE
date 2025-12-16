package com.synkup.campus.repository;

import com.synkup.campus.model.Announcement;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AnnouncementRepository extends MongoRepository<Announcement, String> {
    List<Announcement> findByCampusIdOrderByCreatedAtDesc(String campusId);
    
    List<Announcement> findByCampusIdIsNullOrderByCreatedAtDesc(); // RecN announcements
    
    List<Announcement> findByCampusIdAndEventDateAfterOrderByEventDateAsc(String campusId, LocalDateTime date);
    
    List<Announcement> findByCampusIdAndTypeOrderByCreatedAtDesc(String campusId, String type);
    
    List<Announcement> findByCampusIdIsNullAndTypeOrderByCreatedAtDesc(String type);
}
