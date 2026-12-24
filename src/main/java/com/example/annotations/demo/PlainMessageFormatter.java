package com.example.annotations.demo;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class PlainMessageFormatter implements MessageFormatter {

    @Override
    public String format(String text) {
        return text;
    }
}
