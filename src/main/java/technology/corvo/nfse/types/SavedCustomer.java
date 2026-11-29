package technology.corvo.nfse.types;

/**
 * A saved customer (tomador). {@code address}, {@code indIeDest} (1 contributor, 2 exempt, 9
 * non-contributor) and {@code stateRegistration} fill the recipient of an NF-e.
 */
public record SavedCustomer(
	SavedCustomerAddress address,
	String createdAt,
	String email,
	Integer indIeDest,
	String lastUsedAt,
	String name,
	String stateRegistration,
	String taxId,
	String updatedAt) {}
