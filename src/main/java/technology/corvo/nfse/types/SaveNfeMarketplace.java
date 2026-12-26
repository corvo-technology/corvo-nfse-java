package technology.corvo.nfse.types;

/**
 * Input for {@code nfeMarketplaces().save}; the same CNPJ updates the saved marketplace.
 */
public record SaveNfeMarketplace(
		String name,
		String cnpj,
		String storeId) {}
