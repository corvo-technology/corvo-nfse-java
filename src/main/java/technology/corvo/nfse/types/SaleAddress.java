package technology.corvo.nfse.types;

/** Address of the customer of a sale ({@code integrations().operations().resolve}). */
public record SaleAddress(
	String street,
	String city,
	String state,
	String zip,
	String country,
	String municipalityCode) {}
