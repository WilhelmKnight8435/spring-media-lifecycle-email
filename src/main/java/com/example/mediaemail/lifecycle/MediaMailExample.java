package com.example.mediaemail.lifecycle;

import com.example.mediaemail.config.ApplicationProperties;
import com.example.mediaemail.infrai.InfraiClient;

public final class MediaMailExample {
    private MediaMailExample() {}

    public static void main(String[] args) throws Exception {
        InfraiClient client = new InfraiClient(ApplicationProperties.fromEnvironment());
        String recipient = System.getenv().getOrDefault("DEMO_EMAIL_TO", "creator@example.com");
        String templateName = "media-course-media-ready";
        client.createTemplate(templateName, "Your lesson is ready", "<p>{{title}} is ready for review.</p>");
        MediaLifecycleService service = new MediaLifecycleService(client);
        String envelope = service.deliverWhenReady(new MediaAsset("asset-101", "Intro to Cameras", recipient, ProcessingStatus.READY));
        System.out.println("message_id response: " + envelope);
    }
}
