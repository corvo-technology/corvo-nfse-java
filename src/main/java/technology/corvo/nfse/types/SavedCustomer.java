package technology.corvo.nfse.types;

/**
 * A saved customer (tomador). {@code address}, {@code indIeDest} (1 contributor, 2 exempt, 9
 * non-contributor) and {@code stateRegistration} fill the recipient of an NF-e.
 */
public record SavedCustomer(
	SavedCustomerAddress address,
	String createdAt,
	String email,
	SavedForeignCustomer foreign,
	String id,
	Integer indIeDest,
	String lastUsedAt,
	String name,
	String stateRegistration,
	String taxId,
	String updatedAt) {

	/** The components before contract 0.6.0; kept so callers of the previous constructor still compile. */
	public SavedCustomer(
			SavedCustomerAddress address,
			String createdAt,
			String email,
			Integer indIeDest,
			String lastUsedAt,
			String name,
			String stateRegistration,
			String taxId,
			String updatedAt) {
		this(
				address,
				createdAt,
				email,
				null,
				null,
				indIeDest,
				lastUsedAt,
				name,
				stateRegistration,
				taxId,
				updatedAt);
	}
}
