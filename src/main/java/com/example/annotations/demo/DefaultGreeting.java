package com.example.annotations.demo;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!dev")
public class DefaultGreeting implements ProfileGreeting {

    @Override
    public String message() {
        return "The dev profile is not active";
    }
}
