package technology.corvo.nfse.types;

public record SaleCustomer(String taxId, String name, String email, SaleAddress address) {

	public static SaleCustomer ofTaxId(String taxId) {
		return new SaleCustomer(taxId, null, null, null);
	}
}
