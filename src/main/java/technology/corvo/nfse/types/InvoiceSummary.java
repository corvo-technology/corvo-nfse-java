package technology.corvo.nfse.types;

/**
 * What {@code invoices().listAll} ({@code type=all}) shows of each document. {@code type} is {@code nfse},
 * {@code nfe} or {@code nfce}; {@code amount} is a decimal text. Read the whole document with {@code
 * invoices().getDocument}.
 */
public record InvoiceSummary(
	String id,
	String type,
	String companyId,
	String environment,
	String status,
	Long number,
	String accessKey,
	String amount,
	String externalId,
	String issuedAt,
	String createdAt) {}
