package technology.corvo.nfse.types;

/** One workspace of {@link WorkspaceUsageReport}; {@code isPrincipal} marks the workspace of the plan itself. */
public record WorkspaceUsageRow(
		String id,
		String name,
		String externalId,
		Integer monthlyLimit,
		Integer used,
		Integer remaining,
		Boolean isPrincipal) {}
