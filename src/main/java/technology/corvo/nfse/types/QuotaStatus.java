package technology.corvo.nfse.types;

/**
 * The {@code billing.usage} response: current emission quota. {@code reason} is set when {@code
 * canEmit} is false: no_credits, daily_limit_exceeded, company_limit_exceeded, plan_blocked or
 * workspace_limit_reached. {@code shared} is present when the workspace spends the notes of another
 * workspace; the figures are its own.
 */
public record QuotaStatus(
		Boolean canEmit,
		Integer creditsRemaining,
		Integer avulsoBalance,
		Integer creditsUsed,
		Integer creditsReserved,
		Integer monthlyAllowance,
		Integer dailyUsage,
		Integer dailyLimit,
		Integer activeCompanies,
		Integer maxActiveCompanies,
		String periodStart,
		String periodEnd,
		String reason,
		Boolean shared) {

	/** The components before contract 0.7.0; kept so callers of the previous constructor still compile. */
	public QuotaStatus(
			Boolean canEmit,
			Integer creditsRemaining,
			Integer avulsoBalance,
			Integer creditsUsed,
			Integer creditsReserved,
			Integer monthlyAllowance,
			Integer dailyUsage,
			Integer dailyLimit,
			Integer activeCompanies,
			Integer maxActiveCompanies,
			String periodStart,
			String periodEnd,
			String reason) {
		this(
				canEmit,
				creditsRemaining,
				avulsoBalance,
				creditsUsed,
				creditsReserved,
				monthlyAllowance,
				dailyUsage,
				dailyLimit,
				activeCompanies,
				maxActiveCompanies,
				periodStart,
				periodEnd,
				reason,
				null);
	}
}
