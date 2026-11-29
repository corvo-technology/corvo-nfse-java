package technology.corvo.nfse.types;

/** A short line of an NF-e or NFC-e in the overview ({@code recentInvoices}); see {@link InvoiceOverview#recentInvoices()}. */
public record OverviewNfeItem(
	String id,
	String type,
	String companyId,
	String environment,
	String status,
	Double number,
	String accessKey,
	String amount,
	String recipientName,
	String externalId,
	String authorizedAt,
	String createdAt) {}
