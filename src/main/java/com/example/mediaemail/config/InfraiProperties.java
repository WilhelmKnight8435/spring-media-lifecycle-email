package com.example.mediaemail.config;

public record InfraiProperties(String baseUrl, String apiKey) {
    public InfraiProperties {
        if (baseUrl == null || baseUrl.isBlank()) throw new IllegalArgumentException("baseUrl is required");
        if (apiKey == null || apiKey.isBlank()) throw new IllegalArgumentException("INFRAI_API_KEY is required");
    }
}
