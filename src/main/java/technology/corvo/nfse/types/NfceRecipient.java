package technology.corvo.nfse.types;

/**
 * The consumer of an NFC-e (model 65). Optional: leave the recipient out for an unidentified
 * consumer. The CPF/CNPJ is required from the limit of the state, and an address is required for a
 * delivery sale ({@code indPres = 4}).
 */
public record NfceRecipient(
	String taxId,
	String name,
	String email,
	NfeAddress address) {

	public static NfceRecipient ofTaxId(String taxId) {
		return new NfceRecipient(taxId, null, null, null);
	}
}
