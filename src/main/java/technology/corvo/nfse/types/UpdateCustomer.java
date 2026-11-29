package technology.corvo.nfse.types;

/**
 * Input for {@code customers().update}; {@code null} fields are not sent (use the {@code Map} overload to
 * send {@code null} and remove a saved value).
 *
 * @param address the address used to fill the NF-e recipient
 * @param indIeDest 1 contributor, 2 exempt, 9 non-contributor
 */
public record UpdateCustomer(
	String email,
	String name,
	SavedCustomerAddress address,
	Integer indIeDest,
	String stateRegistration) {

	/** Without the NF-e fields; kept so callers of the previous constructor still compile. */
	public UpdateCustomer(String email, String name) {
		this(email, name, null, null, null);
	}
}
