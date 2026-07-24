package com.nextgame.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class NextGameApplication {
    public static void main(String[] args) {
        SpringApplication.run(NextGameApplication.class, args);
    }
}
