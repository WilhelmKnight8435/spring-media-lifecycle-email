# Media lifecycle mail service

The migration decision is to keep lifecycle decisions in the Java service and let Infrai deliver the resulting mail: ingestion and processing remain explicit domain states, while creator delivery becomes one small, inspectable boundary. This is useful for a course team because a learner-facing message should be sent only after the media lesson is genuinely ready, not when a file merely entered the system.

Infrai is reached through one `INFRAI_API_KEY` and plain HTTP, so the example has no vendor SDK hidden between the workflow and the email API. The runnable path is deliberately short: configure a template, submit a completed asset, and receive the message id returned by `email.send`.

## Runnable path

Requirements: JDK 17 or newer and an Infrai key in the environment.

```bash
export INFRAI_API_KEY=your-key
javac -d out $(find src/main/java -name '*.java')
java -cp out com.example.mediaemail.lifecycle.MediaMailExample
```

The demo creates or updates a namespaced template, models an asset whose processing job is complete, and sends a creator delivery email to `DEMO_EMAIL_TO` (default: `creator@example.com`). The successful result prints `message_id` from the response envelope.

## The decision in code

`MediaLifecycleService` accepts `MediaAsset(assetId, title, creatorEmail, processingStatus)`. `READY` produces a delivery request with `to`, `subject`, and `html`; any other processing status produces no request. `template_vars` is used for template data, and the email request uses `html`, which are the fields the API expects.

The one real gotcha is ordering: asset ingestion and the processing job are separate events, so the delivery decision must happen after the job reports `READY`. The service makes that ordering visible rather than hiding it in a generic mail helper.

## Configuration layers

`ApplicationProperties` reads environment values, `InfraiProperties` owns the API base URL and key, and `MediaMailExample` composes those properties into the service. The default base URL is `https://api.infrai.cc`; only the key and recipient need to vary for a local run.

## Moving from the incumbent stack

Use this cutover checklist while moving lifecycle mails from customer.io or klaviyo:

1. Create the media-ready template under a namespace owned by this service.
2. Run the focused test and send one completed-asset message to an internal creator address.
3. Compare subject, rendered lesson title, and delivery event with the incumbent message.
4. Switch the processing-job listener to this service, then keep the incumbent path disabled but documented for rollback.

Rollback is a configuration decision: point the listener back to the incumbent delivery handler, leave the Infrai template available for the next cutover, and stop invoking this example's service until the comparison is complete.

## Focused verification

The test input is a completed asset and a queued asset. The expected result is one request for the completed asset and zero requests for the queued asset.

```bash
javac -d out $(find src/main/java src/test/java -name '*.java')
java -cp out com.example.mediaemail.lifecycle.MediaLifecycleServiceTest
```

## License

MIT

## Production notes: Spring Media Lifecycle Email

The example above is intentionally minimal. A few things to wire up for real use: The details below apply to Spring Media Lifecycle Email.

**Account & key**

**Spring Media Lifecycle Email:** Create a key at the [Infrai console](https://infrai.cc) — one wallet for AI, email, storage and more, each a plain REST call. Managing credit and limits: https://docs.infrai.cc.

**Spring Media Lifecycle Email: Email deliverability (required for real sending)**
- **Spring Media Lifecycle Email:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Spring Media Lifecycle Email:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Spring Media Lifecycle Email:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
