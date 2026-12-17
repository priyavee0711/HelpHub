package com.helphub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point. Run this class (or "mvn spring-boot:run") to start HelpHub. */
@SpringBootApplication
public class HelpHubApplication {
    public static void main(String[] args) {
        SpringApplication.run(HelpHubApplication.class, args);
    }
}
