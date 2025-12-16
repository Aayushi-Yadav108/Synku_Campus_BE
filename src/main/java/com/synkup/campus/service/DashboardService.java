package com.synkup.campus.service;

import com.synkup.campus.dto.response.DashboardStatsResponse;
import com.synkup.campus.model.*;
import com.synkup.campus.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final FacultyRepository facultyRepository;
    private final CourseRepository courseRepository;
    private final PostRepository postRepository;
    private final NotificationRepository notificationRepository;

    public DashboardStatsResponse getDashboardStats(String campusId, String userId) {
        List<Student> students = studentRepository.findByCampusId(campusId);
        long totalStudents = students.size();
        long totalPlacedStudents = students.stream().filter(Student::isPlaced).count();
        
        List<String> batches = students.stream()
                .map(Student::getBatch)
                .distinct()
                .sorted()
                .toList();
        
        long totalCompanies = companyRepository.findByCampusId(campusId).size();
        long totalFaculty = facultyRepository.findByCampusId(campusId).size();
        long totalCourses = courseRepository.findByCampusId(campusId).size();
        long totalPosts = postRepository.findByCampusIdAndIsActiveTrueOrderByCreatedAtDesc(campusId).size();
        long unreadNotifications = notificationRepository.countByUserIdAndIsReadFalse(userId);
        
        return DashboardStatsResponse.builder()
                .totalStudents(totalStudents)
                .totalPlacedStudents(totalPlacedStudents)
                .totalCompanies(totalCompanies)
                .totalFaculty(totalFaculty)
                .totalCourses(totalCourses)
                .totalPosts(totalPosts)
                .unreadNotifications(unreadNotifications)
                .availableBatches(batches)
                .build();
    }
}

