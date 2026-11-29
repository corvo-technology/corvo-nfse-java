package technology.corvo.nfse.types;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * A single webhook delivery attempt record. {@code documentId} is the NF-e or NFC-e of an {@code nfe.*} or
 * {@code nfce.*} event ({@code invoiceId} is absent for them).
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
		String createdAt) {}
