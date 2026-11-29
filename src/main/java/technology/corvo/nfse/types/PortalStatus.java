package technology.corvo.nfse.types;

import java.util.List;

/**
 * Status of the national NFS-e portal ({@code available}, {@code since}, {@code retryAt}), the NF-e
 * authorities already used by emissions ({@code authorities}) and what the connection tests see ({@code
 * connection}).
 */
public record PortalStatus(
	List<Authority> authorities,
	Boolean available,
	Connection connection,
	String environment,
	String retryAt,
	String since) {

	/** An NF-e authority and environment ({@code nfe-<authority>-<tpAmb>}, 1 production, 2 homologation). */
	public record Authority(String authority, Boolean available, String retryAt, String since) {}

	/**
	 * {@code state} is {@code ok}, {@code portal_down}, {@code gov_unreachable_from_us}, {@code no_internet} or
	 * {@code emission_failures}; {@code ourSide} is true when the trouble is on the Corvo side.
	 */
	public record Connection(String state, String since, Boolean ourSide, List<ProbedAuthority> authorities) {}

	public record ProbedAuthority(String authority, Boolean reachable, String checkedAt) {}
}
