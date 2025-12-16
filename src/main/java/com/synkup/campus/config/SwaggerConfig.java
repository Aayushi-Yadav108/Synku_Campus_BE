package com.synkup.campus.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger/OpenAPI Configuration
 * Provides API documentation and interactive testing interface
 * 
 * @author Synkup Development Team
 * @version 1.0.0
 */
@Configuration
public class SwaggerConfig {

    /**
     * Configures OpenAPI documentation for the Synkup Campus Management API
     * 
     * @return OpenAPI configuration object
     */
    @Bean
    public OpenAPI synkupCampusOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Synkup Campus Management API")
                        .description("""
                                Comprehensive REST API for managing campus operations, including:
                                - Campus registration and profile management
                                - Course management
                                - Faculty management
                                - Student tracking
                                - Company visit tracking
                                - Prospectus document management
                                - Notifications
                                - Public landing page data
                                
                                **Authentication Note:** 
                                This service expects the `X-User-Id` header to be provided by the 
                                SYNKUP_CAMPUS_AUTH microservice after successful authentication.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Synkup Support")
                                .email("support@synkup.com")
                                .url("https://synkup.com"))
                        .license(new License()
                                .name("Proprietary")
                                .url("https://synkup.com/license")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080/api")
                                .description("Local Development Server"),
                        new Server()
                                .url("https://api.synkup.com")
                                .description("Production Server")))
                .tags(List.of(
                        new Tag().name("Campus").description("Campus registration and profile management"),
                        new Tag().name("Course").description("Course catalog management"),
                        new Tag().name("Faculty").description("Faculty member management"),
                        new Tag().name("Student").description("Student information management"),
                        new Tag().name("Company").description("Company visit tracking"),
                        new Tag().name("Prospectus").description("Prospectus document management"),
                        new Tag().name("Notification").description("Notification system"),
                        new Tag().name("Dashboard").description("Dashboard statistics and data"),
                        new Tag().name("Landing").description("Public landing page data"),
                        new Tag().name("Review").description("Campus reviews and testimonials")));
    }
}

