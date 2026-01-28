package com.technonext.promo_engine;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableScheduling
public class PromoEngineApplication {
    public static void main(String[] args) {
        SpringApplication.run(PromoEngineApplication.class, args);
    }
}