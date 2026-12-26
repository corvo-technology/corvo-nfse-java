package technology.corvo.nfse.types;

/**
 * The note passes the yearly MEI limit ({@code MEI_LIMIT_EXCEEDED} or {@code MEI_LIMIT_TOLERANCE_EXCEEDED});
 * it is issued all the same.
 */
public record MeiLimitWarning(
		String code,
		String message) {}
