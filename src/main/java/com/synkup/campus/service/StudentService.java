package com.synkup.campus.service;

import com.synkup.campus.model.Student;
import com.synkup.campus.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;

    public Page<Student> getStudentsByBatch(String campusId, String batch, int page, int size, String sortBy) {
        Pageable pageable;
        
        // Default pagination: 1-6 students per page
        if (size > 6) {
            size = 6;
        }
        if (size < 1) {
            size = 1;
        }
        
        // Sorting
        Sort sort = Sort.by(Sort.Direction.ASC, "studentName"); // Default sort by name
        if (sortBy != null) {
            switch (sortBy.toLowerCase()) {
                case "name":
                    sort = Sort.by(Sort.Direction.ASC, "studentName");
                    break;
                case "batch":
                    sort = Sort.by(Sort.Direction.DESC, "batch");
                    break;
                case "performance":
                    // If you have performance field, use it; otherwise sort by name
                    sort = Sort.by(Sort.Direction.DESC, "studentName");
                    break;
                default:
                    sort = Sort.by(Sort.Direction.ASC, "studentName");
            }
        }
        
        pageable = PageRequest.of(page, size, sort);
        
        if (batch != null && !batch.isEmpty()) {
            return studentRepository.findByCampusIdAndBatchOrderByStudentName(campusId, batch, pageable);
        } else {
            // Apply sorting to all students
            return studentRepository.findByCampusId(campusId, pageable);
        }
    }

    public List<Student> searchStudentsInBatch(String campusId, String batch, String searchQuery) {
        List<Student> students;
        if (batch != null && !batch.isEmpty()) {
            students = studentRepository.findByCampusIdAndBatch(campusId, batch);
        } else {
            students = studentRepository.findByCampusId(campusId);
        }
        
        // Filter by search query
        if (searchQuery != null && !searchQuery.isEmpty()) {
            String lowerQuery = searchQuery.toLowerCase();
            return students.stream()
                    .filter(s -> s.getStudentName().toLowerCase().contains(lowerQuery) ||
                               (s.getRollNumber() != null && s.getRollNumber().toLowerCase().contains(lowerQuery)) ||
                               (s.getEmail() != null && s.getEmail().toLowerCase().contains(lowerQuery)))
                    .toList();
        }
        
        return students;
    }

    public List<Student> getPlacedStudents(String campusId) {
        return studentRepository.findByCampusIdAndIsPlacedTrue(campusId);
    }

    public Student getStudentById(String studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
    }

    public List<String> getBatchesByCampus(String campusId) {
        List<Student> students = studentRepository.findByCampusId(campusId);
        return students.stream()
                .map(Student::getBatch)
                .distinct()
                .sorted()
                .toList();
    }
}

