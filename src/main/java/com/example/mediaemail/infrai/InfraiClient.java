package com.example.mediaemail.infrai;

import com.example.mediaemail.config.InfraiProperties;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public final class InfraiClient {
    private final InfraiProperties properties;
    private final HttpClient http;

    public InfraiClient(InfraiProperties properties) {
        this.properties = properties;
        this.http = HttpClient.newHttpClient();
    }

    public String createTemplate(String name, String subject, String html) throws IOException, InterruptedException {
        return request("POST", "/v1/email/template/create", "{\"name\":\"" + json(name) + "\",\"subject\":\"" + json(subject) + "\",\"html\":\"" + json(html) + "\"}");
    }

    public String updateTemplate(String id, String subject, String html) throws IOException, InterruptedException {
        return request("PATCH", "/v1/email/template/update/" + json(id), "{\"subject\":\"" + json(subject) + "\",\"html\":\"" + json(html) + "\"}");
    }

    public String sendEmail(String to, String subject, String html, String templateVars) throws IOException, InterruptedException {
        // canonical capability: email.send
        return request("POST", "/v1/email/send", "{\"to\":\"" + json(to) + "\",\"subject\":\"" + json(subject) + "\",\"html\":\"" + json(html) + "\",\"template_vars\":" + templateVars + "}");
    }

    private String request(String method, String path, String body) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(properties.baseUrl() + path))
                .header("Authorization", "Bearer " + properties.apiKey())
                .header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        String envelope = response.body();
        if (!envelope.contains("\"ok\":true")) throw new IOException("Infrai request rejected: " + envelope);
        return envelope;
    }

    private static String json(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }
}
