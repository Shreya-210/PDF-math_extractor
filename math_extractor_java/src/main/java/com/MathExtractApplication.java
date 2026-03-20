package com.mathextractor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MathExtractApplication {

    public static void main(String[] args) {
        SpringApplication.run(MathExtractApplication.class, args);
        System.out.println("\n✅  MathExtract running at http://localhost:8080\n");
    }
}