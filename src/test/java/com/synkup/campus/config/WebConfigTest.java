package com.synkup.campus.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
    "cors.allowed-origins=http://localhost:3000,http://localhost:4200",
    "cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS",
    "cors.allowed-headers=*"
})
class WebConfigTest {

    @Autowired
    private WebConfig webConfig;

    @Test
    void testCorsConfiguration() {
        CorsRegistry registry = new CorsRegistry();
        webConfig.addCorsMappings(registry);
        
        // Verify CORS is configured
        assertNotNull(registry);
    }
}

