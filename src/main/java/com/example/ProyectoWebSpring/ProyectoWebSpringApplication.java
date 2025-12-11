package com.example.ProyectoWebSpring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.example.ProyectoWebSpring")
public class ProyectoWebSpringApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProyectoWebSpringApplication.class, args);
    }
}