package com.example.annotations.demo;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class DevelopmentGreeting implements ProfileGreeting {

    @Override
    public String message() {
        return "Development profile is active";
    }
}
