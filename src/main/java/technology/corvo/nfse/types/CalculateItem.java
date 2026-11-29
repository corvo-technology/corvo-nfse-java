package technology.corvo.nfse.types;

/**
 * An item of {@code invoices().calculateProducts}: only {@code ncm}, {@code cfop}, {@code quantity} and
 * {@code unitPrice} are required. {@code origin} is the same as {@code tax.origin}, which wins.
 */
public record CalculateItem(
	String code,
	String description,
	String ncm,
	String cfop,
	String unit,
	Double quantity,
	Double unitPrice,
	String gtin,
	String cest,
	Double discount,
	Double freight,
	Double insurance,
	Double other,
	Integer origin,
	Double vTotTrib,
	NfeItemTax tax) {

	public static CalculateItem of(String ncm, String cfop, double quantity, double unitPrice) {
		return new CalculateItem(
			null, null, ncm, cfop, null, quantity, unitPrice, null, null, null, null, null, null, null, null, null);
	}

	public CalculateItem withTax(NfeItemTax tax) {
		return new CalculateItem(
			code, description, ncm, cfop, unit, quantity, unitPrice, gtin, cest, discount, freight, insurance,
			other, origin, vTotTrib, tax);
	}
}
