package com.synkup.campus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class SynkupCampusApplication {

    public static void main(String[] args) {
        SpringApplication.run(SynkupCampusApplication.class, args);
    }
}

