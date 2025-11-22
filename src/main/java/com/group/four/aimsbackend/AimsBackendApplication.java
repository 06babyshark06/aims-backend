package com.group.four.aimsbackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class AimsBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(AimsBackendApplication.class, args);
    }

}
