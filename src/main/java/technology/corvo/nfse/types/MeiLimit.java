package technology.corvo.nfse.types;

/**
 * The yearly revenue limit of a MEI company. When {@code applicable} is {@code false} the amounts may be
 * {@code null}. {@code status} is {@code ok}, {@code near}, {@code exceeded} or {@code tolerance_exceeded}.
 */
public record MeiLimit(
		Boolean applicable,
		Double limit,
		String note,
		String openingDate,
		Double percentUsed,
		Boolean proportional,
		Double remaining,
		Revenue revenue,
		String status,
		Double toleranceLimit,
		Integer year) {

	/** Revenue of the year, by where it was billed. */
	public record Revenue(Double total, Double corvo, Double portal, Double manual) {}
}
