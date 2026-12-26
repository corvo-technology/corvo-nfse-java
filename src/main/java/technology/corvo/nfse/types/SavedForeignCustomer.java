package technology.corvo.nfse.types;

/**
 * What is saved of a customer abroad. {@code taxId} is the NIF; without it, {@code noTaxIdReason} is
 * {@code exempt} or {@code not_required}.
 */
public record SavedForeignCustomer(
		String country,
		String taxId,
		String noTaxIdReason,
		String postalCode,
		String city,
		String region,
		String street,
		String number,
		String district,
		String complement) {}
