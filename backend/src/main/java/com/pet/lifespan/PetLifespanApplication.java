package com.pet.lifespan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PetLifespanApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetLifespanApplication.class, args);
        System.out.println("启动成功~~~");
    }
}