package technology.corvo.nfse.types;

/**
 * Foreign trade data of a service (DPS {@code serv/comExt}), required when the customer is {@code foreign}.
 * The codes are those of the national NFS-e layout.
 */
public record ForeignTrade(
		String serviceMode,
		String relationship,
		String currency,
		Double amountInCurrency,
		String supportMechanismProvider,
		String supportMechanismTaker,
		String temporaryGoodsMovement,
		String importDeclarationNumber,
		String exportRegistrationNumber,
		String invoiceNumber,
		String exchangeContractNumber,
		String sendToMdic,
		String resultCountry) {

	/** The required fields only. */
	public static ForeignTrade of(
			String serviceMode, String relationship, String currency, double amountInCurrency,
			String supportMechanismProvider, String supportMechanismTaker, String temporaryGoodsMovement) {
		return new ForeignTrade(
				serviceMode, relationship, currency, amountInCurrency, supportMechanismProvider, supportMechanismTaker,
				temporaryGoodsMovement, null, null, null, null, null, null);
	}
}
