package com.example.automazier_coursach;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling  // Для підтримки Cron scheduler
public class AutomazierCoursachApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutomazierCoursachApplication.class, args);
    }

}
