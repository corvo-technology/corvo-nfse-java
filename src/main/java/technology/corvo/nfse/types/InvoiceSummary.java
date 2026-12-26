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
	String createdAt,
	String customerName,
	String description,
	Integer itemCount,
	String scheduledFor,
	String portalFlag,
	String errorCode,
	String errorMessage) {

	/** The components before contract 0.6.0; kept so callers of the previous constructor still compile. */
	public InvoiceSummary(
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
			String createdAt) {
		this(
				id,
				type,
				companyId,
				environment,
				status,
				number,
				accessKey,
				amount,
				externalId,
				issuedAt,
				createdAt,
				null,
				null,
				null,
				null,
				null,
				null,
				null);
	}
}
