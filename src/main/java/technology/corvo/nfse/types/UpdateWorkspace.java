package technology.corvo.nfse.types;

/**
 * Input of {@code workspaces().update}; a {@code null} field is not sent, so it stays unchanged. To remove the
 * monthly limit use {@code workspaces().updateFields(id, map)} with {@code "monthlyLimit": null}.
 */
public record UpdateWorkspace(String name, String externalId, Integer monthlyLimit) {

	/** Changes nothing until a {@code with...} method sets a field. */
	public static UpdateWorkspace none() {
		return new UpdateWorkspace(null, null, null);
	}

	public UpdateWorkspace withName(String name) {
		return new UpdateWorkspace(name, externalId, monthlyLimit);
	}

	public UpdateWorkspace withExternalId(String externalId) {
		return new UpdateWorkspace(name, externalId, monthlyLimit);
	}

	public UpdateWorkspace withMonthlyLimit(Integer monthlyLimit) {
		return new UpdateWorkspace(name, externalId, monthlyLimit);
	}
}
