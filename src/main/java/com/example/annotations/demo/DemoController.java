package com.example.annotations.demo;

import java.time.Clock;
import java.time.Instant;

import com.example.annotations.config.CatalogProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
public class DemoController {

    private final MessageFormatter primaryFormatter;
    private final MessageFormatter upperCaseFormatter;
    private final CatalogProperties catalogProperties;
    private final ProfileGreeting profileGreeting;
    private final Clock clock;
    private final String banner;

    @Autowired
    public DemoController(
            MessageFormatter primaryFormatter,
            @Qualifier("upperCaseFormatter") MessageFormatter upperCaseFormatter,
            CatalogProperties catalogProperties,
            ProfileGreeting profileGreeting,
            Clock clock,
            @Value("${demo.banner:Spring annotation demo}") String banner) {
        this.primaryFormatter = primaryFormatter;
        this.upperCaseFormatter = upperCaseFormatter;
        this.catalogProperties = catalogProperties;
        this.profileGreeting = profileGreeting;
        this.clock = clock;
        this.banner = banner;
    }

    @GetMapping("/format")
    public String format(@RequestParam String text) {
        return upperCaseFormatter.format(text);
    }

    @GetMapping("/format/default")
    public String formatWithPrimary(@RequestParam String text) {
        return primaryFormatter.format(text);
    }

    @GetMapping("/configuration")
    public ConfigurationExample configuration() {
        return new ConfigurationExample(
                banner,
                catalogProperties.welcomeMessage(),
                catalogProperties.maxPageSize(),
                profileGreeting.message(),
                Instant.now(clock));
    }

    public record ConfigurationExample(
            String banner,
            String welcomeMessage,
            int maxPageSize,
            String profile,
            Instant serverTime) {
    }
}
