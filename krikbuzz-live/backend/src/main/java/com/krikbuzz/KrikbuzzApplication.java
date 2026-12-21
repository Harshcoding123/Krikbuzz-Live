package com.krikbuzz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Entry point for the Spring Boot application. */
@SpringBootApplication
@EnableScheduling
@EnableAsync
public class KrikbuzzApplication {
    public static void main(String[] args) {
        SpringApplication.run(KrikbuzzApplication.class, args);
    }
}
