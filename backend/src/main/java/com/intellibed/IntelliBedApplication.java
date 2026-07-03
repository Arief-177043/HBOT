package com.intellibed;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class IntelliBedApplication {

    public static void main(String[] args) {
        SpringApplication.run(IntelliBedApplication.class, args);
    }
}
