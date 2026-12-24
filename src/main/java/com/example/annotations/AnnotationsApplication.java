package com.example.annotations;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AnnotationsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AnnotationsApplication.class, args);
    }
}
