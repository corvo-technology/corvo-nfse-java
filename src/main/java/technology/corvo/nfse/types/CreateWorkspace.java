package technology.corvo.nfse.types;

/**
 * Input of {@code workspaces().create}.
 *
 * @param name 2 to 60 characters
 * @param externalId your own reference, unique among the workspaces of your plan (up to 100 characters); may be
 *     {@code null}
 * @param monthlyLimit notes per billing period, 1 to 999999; {@code null} means no limit
 */
public record CreateWorkspace(String name, String externalId, Integer monthlyLimit) {

	public static CreateWorkspace of(String name) {
		return new CreateWorkspace(name, null, null);
	}

	public CreateWorkspace withExternalId(String externalId) {
		return new CreateWorkspace(name, externalId, monthlyLimit);
	}

	public CreateWorkspace withMonthlyLimit(Integer monthlyLimit) {
		return new CreateWorkspace(name, externalId, monthlyLimit);
	}
}
