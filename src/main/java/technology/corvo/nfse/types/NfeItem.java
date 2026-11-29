package technology.corvo.nfse.types;

/**
 * An item of an NF-e or NFC-e. Corvo does not calculate taxes: you inform {@code ncm} (8 digits),
 * {@code cfop} (4 digits) and, in {@code tax}, the CSOSN. Amounts have up to 2 decimals (the unit
 * price up to 10, the quantity up to 4). Leave {@code vTotTrib} out and Corvo fills the approximate
 * taxes from the IBPT table.
 */
public record NfeItem(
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
	Double vTotTrib,
	NfeItemTax tax) {

	/** The required fields only. */
	public static NfeItem of(
		String code, String description, String ncm, String cfop, String unit, double quantity, double unitPrice) {
		return new NfeItem(
			code, description, ncm, cfop, unit, quantity, unitPrice, null, null, null, null, null, null, null, null);
	}

	public NfeItem withTax(NfeItemTax tax) {
		return new NfeItem(
			code, description, ncm, cfop, unit, quantity, unitPrice, gtin, cest, discount, freight, insurance,
			other, vTotTrib, tax);
	}

	public NfeItem withDiscount(double discount) {
		return new NfeItem(
			code, description, ncm, cfop, unit, quantity, unitPrice, gtin, cest, discount, freight, insurance,
			other, vTotTrib, tax);
	}

	public NfeItem withFreight(double freight) {
		return new NfeItem(
			code, description, ncm, cfop, unit, quantity, unitPrice, gtin, cest, discount, freight, insurance,
			other, vTotTrib, tax);
	}
}
