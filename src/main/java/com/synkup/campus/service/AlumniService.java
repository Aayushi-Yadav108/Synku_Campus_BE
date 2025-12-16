package com.synkup.campus.service;

import com.synkup.campus.model.Alumni;
import com.synkup.campus.repository.AlumniRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlumniService {

    private final AlumniRepository alumniRepository;

    public List<Alumni> getAlumniByCampus(String campusId) {
        return alumniRepository.findByCampusIdOrderByGraduationYearDesc(campusId);
    }

    public List<Alumni> getAlumniByYear(String campusId, String graduationYear) {
        return alumniRepository.findByCampusIdAndGraduationYear(campusId, graduationYear);
    }

    public List<Alumni> getAlumniCarousel(String campusId, int limit) {
        List<Alumni> alumni = alumniRepository.findByCampusIdOrderByGraduationYearDesc(campusId);
        return alumni.stream()
                .limit(limit)
                .toList();
    }

    public Alumni getAlumniById(String alumniId) {
        return alumniRepository.findById(alumniId)
                .orElseThrow(() -> new IllegalArgumentException("Alumni not found"));
    }
}

