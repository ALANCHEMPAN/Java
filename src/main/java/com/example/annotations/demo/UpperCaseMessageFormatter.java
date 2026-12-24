package com.example.annotations.demo;

import java.util.Locale;

import org.springframework.stereotype.Component;

@Component("upperCaseFormatter")
public class UpperCaseMessageFormatter implements MessageFormatter {

    @Override
    public String format(String text) {
        return text.toUpperCase(Locale.ROOT);
    }
}
