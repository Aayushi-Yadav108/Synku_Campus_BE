package com.synkup.campus.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Security configuration for the application.
 * Note: Authentication is handled by SYNKUP_CAMPUS_AUTH microservice.
 * This service validates X-User-Id header from authenticated requests.
 */
@Configuration
public class SecurityConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Disable default error page exposure
        registry.addRedirectViewController("/error", "/api/public/landing/campuses");
    }
}

