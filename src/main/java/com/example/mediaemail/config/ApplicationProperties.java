package com.example.mediaemail.config;

public final class ApplicationProperties {
    private ApplicationProperties() {}

    public static InfraiProperties fromEnvironment() {
        String baseUrl = System.getenv().getOrDefault("INFRAI_BASE_URL", "https://api.infrai.cc");
        return new InfraiProperties(baseUrl, System.getenv("INFRAI_API_KEY"));
    }
}
