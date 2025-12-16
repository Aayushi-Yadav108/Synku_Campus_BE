package com.synkup.campus.service;

import com.synkup.campus.model.AboutContent;
import com.synkup.campus.repository.AboutContentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AboutContentService {

    private final AboutContentRepository aboutContentRepository;

    public AboutContent getAboutRecN() {
        return aboutContentRepository.findByTitleAndIsActiveTrue("About RecN")
                .orElseGet(() -> {
                    // Return default content if not found
                    return AboutContent.builder()
                            .title("About RecN")
                            .content("RecN is a comprehensive platform connecting campuses, students, and companies. " +
                                    "We facilitate seamless interactions between educational institutions and industry partners, " +
                                    "enabling better placement opportunities and career growth.")
                            .isActive(true)
                            .build();
                });
    }

    @Transactional
    public AboutContent updateAboutRecN(String content) {
        Optional<AboutContent> existing = aboutContentRepository.findByTitleAndIsActiveTrue("About RecN");
        
        if (existing.isPresent()) {
            AboutContent aboutContent = existing.get();
            aboutContent.setContent(content);
            return aboutContentRepository.save(aboutContent);
        } else {
            AboutContent newContent = AboutContent.builder()
                    .title("About RecN")
                    .content(content)
                    .isActive(true)
                    .build();
            return aboutContentRepository.save(newContent);
        }
    }
}

