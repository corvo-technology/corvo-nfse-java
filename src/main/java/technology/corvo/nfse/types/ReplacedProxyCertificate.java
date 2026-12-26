package technology.corvo.nfse.types;

/**
 * The new office certificate after a replacement, with the number of companies moved to it.
 */
public record ReplacedProxyCertificate(
		String id,
		String purpose,
		String status,
		String serialNumber,
		String issuer,
		String validFrom,
		String validUntil,
		String holderName,
		String holderKind,
		Integer companiesCount,
		String createdAt,
		Integer movedCompanies,
		Boolean holderChanged) {}
