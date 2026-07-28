package com.example.training;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TrainingApplication {

    private static final Logger log = LoggerFactory.getLogger(TrainingApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(TrainingApplication.class, args);
    }

    @Bean
    ApplicationRunner onStartup() {
        return args -> log.info("経費精算サービスを起動しました");
    }
}
