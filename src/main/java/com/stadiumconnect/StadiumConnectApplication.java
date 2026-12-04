package com.stadiumconnect;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class StadiumConnectApplication {
    public static void main(String[] args) {
        SpringApplication.run(StadiumConnectApplication.class, args);
    }
}
