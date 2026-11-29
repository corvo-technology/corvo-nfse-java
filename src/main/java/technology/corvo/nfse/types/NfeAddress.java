package technology.corvo.nfse.types;

/**
 * Address of an NF-e or NFC-e recipient. {@code zip} is the CEP (8 digits) and {@code cityCode} the
 * IBGE code (7 digits).
 */
public record NfeAddress(
	String street,
	String number,
	String district,
	String zip,
	String cityCode,
	String city,
	String state,
	String complement) {

	/** Without {@code complement}. */
	public NfeAddress(
		String street, String number, String district, String zip, String cityCode, String city, String state) {
		this(street, number, district, zip, cityCode, city, state, null);
	}
}
