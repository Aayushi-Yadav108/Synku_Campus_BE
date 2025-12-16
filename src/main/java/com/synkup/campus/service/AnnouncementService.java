package com.synkup.campus.service;

import com.synkup.campus.model.Announcement;
import com.synkup.campus.repository.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    public List<Announcement> getRecNAnnouncements(int limit) {
        List<Announcement> announcements = announcementRepository.findByCampusIdIsNullOrderByCreatedAtDesc();
        return announcements.stream()
                .limit(limit)
                .toList();
    }

    public List<Announcement> getCampusAnnouncements(String campusId) {
        return announcementRepository.findByCampusIdOrderByCreatedAtDesc(campusId);
    }

    public List<Announcement> getDailyNotices(String campusId) {
        LocalDateTime now = LocalDateTime.now();
        return announcementRepository.findByCampusIdAndEventDateAfterOrderByEventDateAsc(campusId, now);
    }

    public List<Announcement> getAnnouncementsByType(String campusId, String type) {
        if (campusId == null || campusId.isEmpty()) {
            return announcementRepository.findByCampusIdIsNullAndTypeOrderByCreatedAtDesc(type);
        }
        return announcementRepository.findByCampusIdAndTypeOrderByCreatedAtDesc(campusId, type);
    }

    public Announcement getAnnouncementById(String announcementId) {
        return announcementRepository.findById(announcementId)
                .orElseThrow(() -> new IllegalArgumentException("Announcement not found"));
    }
}

