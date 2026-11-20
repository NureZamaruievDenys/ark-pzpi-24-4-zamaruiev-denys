package com.diary.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PersonalDiaryBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(PersonalDiaryBackendApplication.class, args);
    }

}
