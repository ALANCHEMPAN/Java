package com.example.annotations.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "catalog")
public record CatalogProperties(String welcomeMessage, int maxPageSize) {
}
