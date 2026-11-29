package technology.corvo.nfse.types;

/**
 * The recipient of an NF-e (model 55).
 *
 * @param taxId CPF or CNPJ
 * @param indIeDest {@code 1} contributor (needs {@code stateRegistration}), {@code 2} exempt, {@code 9}
 *     non-contributor
 */
public record NfeRecipient(
	String taxId,
	String name,
	Integer indIeDest,
	String stateRegistration,
	String email,
	NfeAddress address) {

	/** A non-contributor recipient ({@code indIeDest = 9}). */
	public static NfeRecipient nonContributor(String taxId, String name, NfeAddress address) {
		return new NfeRecipient(taxId, name, 9, null, null, address);
	}
}
