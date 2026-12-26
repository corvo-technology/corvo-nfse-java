package technology.corvo.nfse.types;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;

/**
 * The body of a webhook delivery. Verify the signature over the raw bytes first ({@code CorvoWebhooks}), then
 * read it with Jackson. {@code type} is one of the {@code WebhookEvent} constants or {@code webhook.test}.
 * {@code workspaceId} is the workspace where the event happened; it is {@code null} only on events stored before
 * contract 0.7.0. The webhooks of the workspace that pays also receive the events of the workspaces that use
 * its plan.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record WebhookEventEnvelope(
		String id,
		String type,
		String environment,
		String createdAt,
		JsonNode data,
		String workspaceId) {}
