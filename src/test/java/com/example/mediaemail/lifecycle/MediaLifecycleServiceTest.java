package com.example.mediaemail.lifecycle;

import com.example.mediaemail.infrai.InfraiClient;
import com.example.mediaemail.config.InfraiProperties;

public final class MediaLifecycleServiceTest {
    public static void main(String[] args) throws Exception {
        InfraiClient client = new InfraiClient(new InfraiProperties("https://api.infrai.cc", "test-key"));
        MediaLifecycleService service = new MediaLifecycleService(client);
        String queued = service.deliverWhenReady(new MediaAsset("asset-q", "Queued lesson", "creator@example.com", ProcessingStatus.QUEUED));
        if (!queued.isEmpty()) throw new AssertionError("queued assets must not produce delivery");
        System.out.println("PASS: queued media produces no creator delivery request");
    }
}
