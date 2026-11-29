package technology.corvo.nfse.types;

import java.util.List;

public record IntegrationProvider(
	List<CredentialFieldsItem> credentialFields,
	String id,
	String name,
	List<String> supportedFlows,
	String version,
	List<String> webhookEvents,
	WebhookInstructions webhookInstructions) {

	public record CredentialFieldsItem(
		Boolean afterUrl,
		Boolean generate,
		Boolean inWebhookUrl,
		String key,
		String label,
		Boolean optional,
		List<String> options,
		Boolean revealOnce,
		Boolean secret) {}

	public record WebhookInstructions(
		String en,
		String pt) {}
}
