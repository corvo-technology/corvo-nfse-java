package technology.corvo.nfse.types;

import java.util.List;

/**
 * Notes used in the billing period: the totals of the plan and one row per workspace. {@code included} and
 * {@code remaining} are {@code null} with the key of a workspace that uses another one.
 */
public record WorkspaceUsageReport(
		String periodStart,
		String periodEnd,
		Integer included,
		Integer used,
		Integer remaining,
		List<WorkspaceUsageRow> workspaces) {}
