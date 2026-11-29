package technology.corvo.nfse.types;

public record IntegrationOperation(
	Integer amountCents,
	String blockReason,
	String commercialState,
	String connectionId,
	String createdAt,
	String currency,
	Customer customer,
	String environment,
	String fiscalStatus,
	String id,
	String invoiceId,
	String operationKey,
	String paidAt,
	String provider,
	String updatedAt) {

	public record Customer(
		Address address,
		String email,
		String name,
		String taxId,
		Boolean taxIdMasked) {}

	public record Address(
		String city,
		String country,
		String municipalityCode,
		String state,
		String street,
		String zip) {}
}
