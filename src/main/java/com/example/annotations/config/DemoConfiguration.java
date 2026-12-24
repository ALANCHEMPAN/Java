package com.example.annotations.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoConfiguration {

    @Bean
    public Clock applicationClock() {
        return Clock.systemUTC();
    }
}
