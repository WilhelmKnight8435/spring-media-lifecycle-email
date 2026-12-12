package com.example.mediaemail.lifecycle;

import com.example.mediaemail.infrai.InfraiClient;
import java.io.IOException;

public final class MediaLifecycleService {
    private final InfraiClient client;

    public MediaLifecycleService(InfraiClient client) { this.client = client; }

    public String deliverWhenReady(MediaAsset asset) throws IOException, InterruptedException {
        if (asset.processingStatus() != ProcessingStatus.READY) return "";
        String subject = "Your lesson is ready: " + asset.title();
        String html = "<p>Your lesson <strong>" + asset.title() + "</strong> is ready for review.</p>";
        return client.sendEmail(asset.creatorEmail(), subject, html, "{\"assetId\":\"" + asset.assetId() + "\"}");
    }
}
