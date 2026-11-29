package technology.corvo.nfse.types;

/**
 * The address saved with a customer, used to fill the NF-e recipient. {@code zip} is the CEP (8 digits) and
 * {@code cityCode} the IBGE code (7 digits).
 */
public record SavedCustomerAddress(
	String street,
	String number,
	String district,
	String zip,
	String cityCode,
	String city,
	String state,
	String complement) {}
