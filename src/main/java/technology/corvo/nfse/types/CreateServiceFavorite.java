package technology.corvo.nfse.types;

/**
 * Input for {@code serviceFavorites().create}. {@code kind} is {@code service} (default) or {@code product};
 * a product needs {@code ncm}, {@code cfop}, {@code unit} and {@code unitPrice}, and {@code description} is
 * its name (up to 120 characters).
 */
public record CreateServiceFavorite(
	Double amountCents,
	String description,
	String label,
	String municipalityCode,
	String serviceCode,
	String kind,
	String code,
	String ncm,
	String cfop,
	String csosn,
	String cest,
	String gtin,
	Integer origin,
	String unit,
	Double unitPrice) {

	/** A service favorite; kept so callers of the previous constructor still compile. */
	public CreateServiceFavorite(
		Double amountCents, String description, String label, String municipalityCode, String serviceCode) {
		this(
			amountCents, description, label, municipalityCode, serviceCode, null, null, null, null, null, null,
			null, null, null, null);
	}

	/** A product favorite. */
	public static CreateServiceFavorite product(
		String label, String description, String code, String ncm, String cfop, String unit, double unitPrice) {
		return new CreateServiceFavorite(
			null, description, label, null, null, "product", code, ncm, cfop, null, null, null, null, unit,
			unitPrice);
	}
}
