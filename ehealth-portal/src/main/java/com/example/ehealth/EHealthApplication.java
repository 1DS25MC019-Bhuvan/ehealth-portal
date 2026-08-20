package com.example.ehealth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the E-Health Service Portal.
 * Running this class starts an embedded Tomcat server on port 8080
 * and serves both the REST APIs (under /api/**) and the static
 * HTML/CSS/JS frontend (under src/main/resources/static).
 */
@SpringBootApplication
public class EHealthApplication {

    public static void main(String[] args) {
        SpringApplication.run(EHealthApplication.class, args);
    }
}
