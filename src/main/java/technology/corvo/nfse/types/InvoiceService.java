package technology.corvo.nfse.types;

public record InvoiceService(
	String code,
	String description,
	ServiceFiscal fiscal,
	ForeignTrade foreignTrade,
	String municipalityCode,
	String serviceProfileId) {

	/** The components before contract 0.6.0; kept so callers of the previous constructor still compile. */
	public InvoiceService(
			String code,
			String description,
			ServiceFiscal fiscal,
			String municipalityCode,
			String serviceProfileId) {
		this(
				code,
				description,
				fiscal,
				null,
				municipalityCode,
				serviceProfileId);
	}
}
