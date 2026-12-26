package technology.corvo.nfse.types;

/**
 * A workspace that uses your plan. Send {@code id} with {@code corvo.withWorkspace(id)}. {@code monthlyLimit}
 * (notes per billing period) and {@code remaining} are {@code null} without a limit; {@code used} counts the
 * current billing period.
 */
public record Workspace(
		String id,
		String name,
		String externalId,
		Integer monthlyLimit,
		Integer used,
		Integer remaining,
		String createdAt) {}
