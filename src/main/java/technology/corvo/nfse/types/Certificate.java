package technology.corvo.nfse.types;

/** An A1 (PKCS#12) fiscal certificate stored for a company. */
public record Certificate(
	String id,
	String companyId,
	String serialNumber,
	String issuer,
	String subject,
	String fingerprint,
	String validFrom,
	String validUntil,
	String status,
	String createdAt,
	String purpose) {

	/** The components before contract 0.6.0; kept so callers of the previous constructor still compile. */
	public Certificate(
			String id,
			String companyId,
			String serialNumber,
			String issuer,
			String subject,
			String fingerprint,
			String validFrom,
			String validUntil,
			String status,
			String createdAt) {
		this(
				id,
				companyId,
				serialNumber,
				issuer,
				subject,
				fingerprint,
				validFrom,
				validUntil,
				status,
				createdAt,
				null);
	}
}
