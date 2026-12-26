package technology.corvo.nfse.types;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * A single webhook delivery attempt record. {@code documentId} is the NF-e or NFC-e of an {@code nfe.*} or
 * {@code nfce.*} event ({@code invoiceId} is absent for them).
 * {@code workspaceId} is only set on a delivery to your webhooks for an event of a workspace that uses your plan.
 */
public record WebhookDelivery(
		String id,
		String tenantId,
		String webhookConfigId,
		String eventType,
		String environment,
		String url,
		String invoiceId,
		String documentId,
		JsonNode payload,
		Integer statusCode,
		JsonNode responseBody,
		String errorMessage,
		String status,
		Integer durationMs,
		Integer retryCount,
		String nextRetryAt,
		String lastError,
		String createdAt,
		String workspaceId) {

	/** The components before contract 0.7.0; kept so callers of the previous constructor still compile. */
	public WebhookDelivery(
			String id,
			String tenantId,
			String webhookConfigId,
			String eventType,
			String environment,
			String url,
			String invoiceId,
			String documentId,
			JsonNode payload,
			Integer statusCode,
			JsonNode responseBody,
			String errorMessage,
			String status,
			Integer durationMs,
			Integer retryCount,
			String nextRetryAt,
			String lastError,
			String createdAt) {
		this(
				id,
				tenantId,
				webhookConfigId,
				eventType,
				environment,
				url,
				invoiceId,
				documentId,
				payload,
				statusCode,
				responseBody,
				errorMessage,
				status,
				durationMs,
				retryCount,
				nextRetryAt,
				lastError,
				createdAt,
				null);
	}
}
